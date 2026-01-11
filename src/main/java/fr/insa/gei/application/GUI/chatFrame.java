package fr.insa.gei.application.GUI;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalTime;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.JTextPane;
import javax.swing.text.BadLocationException;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;

import fr.insa.gei.application.People_Manager.User_Manager.Contact;
import fr.insa.gei.application.databases.DatabaseContactList;
import fr.insa.gei.application.databases.Databasesql;
import fr.insa.gei.application.network.manager.TcpManager;
import fr.insa.gei.application.network.manager.ThreadManager;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class chatFrame extends JFrame implements updatableWindows{

    private static final Logger LOGGER = LogManager.getLogger(chatFrame.class);


    private String contactName;
    private final Long contactId;
    private JTextPane champMessage;

    private final StyledDocument doc;
    private final SimpleAttributeSet leftStyle;
    private final SimpleAttributeSet rightStyle;

    
    public chatFrame(String Name, Long Id){

        this.contactName = Name;
        this.contactId = Id;

        setTitle("Message with " + contactName);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setPreferredSize(new Dimension(400,500));
        setLayout(new BorderLayout());

        WindowManager.register(this);

        JButton sendButton = new JButton("Send");
        JTextField mField = new JTextField("message");

        JPanel p = new JPanel(new FlowLayout());

        p.add(mField);
        p.add(sendButton);

        sendButton.addActionListener(e -> sendMessage(mField.getText()));

        leftStyle = new SimpleAttributeSet();
        StyleConstants.setAlignment(leftStyle, StyleConstants.ALIGN_LEFT);
        StyleConstants.setForeground(leftStyle, Color.BLACK);
        StyleConstants.setFontFamily(leftStyle, "SansSerif");
        StyleConstants.setFontSize(leftStyle, 12);

        // 3. Définir le style "Moi" (Aligné à DROITE, par ex en Bleu)
        rightStyle = new SimpleAttributeSet();
        StyleConstants.setAlignment(rightStyle, StyleConstants.ALIGN_RIGHT);
        StyleConstants.setForeground(rightStyle, new Color(0, 102, 204)); // Bleu sympa
        StyleConstants.setFontFamily(rightStyle, "SansSerif");
        StyleConstants.setFontSize(rightStyle, 12);

        champMessage = new JTextPane();
        champMessage.setEditable(false);
        doc = champMessage.getStyledDocument();

        ResultSet rs = Databasesql.selectDiscussion(contactId);

        try {
            while (rs.next()) {
                String expediteur = rs.getString("expediteur");
                String messages = rs.getString("contenu");
                if (expediteur.equals("user")){
                    appendToPane(messages, rightStyle);
                }else {
                    appendToPane(messages, leftStyle);
                }
            }
            rs.getStatement().getConnection().close();
        } catch (SQLException e) {
            LOGGER.error("Problème de catch. Error code : {}", e.getMessage());
        }
        
        getContentPane().add(p, BorderLayout.PAGE_END);
        getContentPane().add(new JScrollPane(champMessage), BorderLayout.CENTER);

        pack();
    }


    private void sendMessage(String text){

        LocalTime timestamp = LocalTime.now();

        Databasesql.insertDiscussion(contactId, "user", text, timestamp);

        appendToPane(text, rightStyle);
        try {

            Contact contact = DatabaseContactList.getContact(contactId);

            ThreadManager.startThread(() -> TcpManager.runClientTcp(contact.getIpAddress(), contact.getTcpPortInt(), text));
        } catch (Exception e) {
            LOGGER.error("Erreur pour récupèrer le contact. Error code : {} ", e.getMessage());
        }

        

    }


    private void appendToPane(String msg, SimpleAttributeSet style) {
        try {

            // Position actuelle curseur (fin du doc)
            int length = doc.getLength();

            String msgWithNewLine = msg + "\n";
            
            // Insérer le texte
            doc.insertString(length, msgWithNewLine, style);
            
            // APPLIQUER L'ALIGNEMENT (C'est l'étape clé)
            // On applique le style au paragraphe qu'on vient d'insérer
            doc.setParagraphAttributes(length, msgWithNewLine.length(), style, false);

            // Auto-scroll en bas
            champMessage.setCaretPosition(doc.getLength());

        } catch (BadLocationException e) {
            LOGGER.error("Error sur la position des messages. Error code : {}", e.getMessage());
        }
    }



    @Override
    public void updateData(String message) {
        appendToPane(message, leftStyle);
        LocalTime timestamp = LocalTime.now();
        Databasesql.insertDiscussion(contactId, "autre", message, timestamp);
    }

    @Override
    public String getWindowId() {
        return this.contactId.toString();
    }

}
