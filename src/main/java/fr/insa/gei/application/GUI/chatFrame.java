package fr.insa.gei.application.GUI;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import fr.insa.gei.application.People_Manager.User_Manager.Contact;
import fr.insa.gei.application.databases.DatabaseContactList;
import fr.insa.gei.application.databases.Databasesql;
import fr.insa.gei.application.network.manager.TcpManager;
import fr.insa.gei.application.network.manager.ThreadManager;

public class chatFrame extends JFrame implements updatableWindows{

    private static final Logger LOGGER = LogManager.getLogger(chatFrame.class);

    private String contactName;
    private final Long contactId;
    
    // Remplacement du JTextPane par un JPanel conteneur
    private JPanel chatPanel; 
    private JScrollPane scrollPane;

    // Couleurs modernes
    private final Color MY_BG_COLOR = new Color(0, 122, 255); // Bleu type iMessage
    private final Color MY_TEXT_COLOR = Color.WHITE;
    private final Color OTHER_BG_COLOR = new Color(229, 229, 234); // Gris clair
    private final Color OTHER_TEXT_COLOR = Color.BLACK;

    public chatFrame(String Name, Long Id) {
        this.contactName = Name;
        this.contactId = Id;

        setTitle("Discussion avec " + contactName);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setPreferredSize(new Dimension(450, 600)); // Un peu plus grand
        setLayout(new BorderLayout());

        WindowManager.register(this);

        // --- ZONE DE CHAT (CENTRE) ---
        chatPanel = new JPanel();
        chatPanel.setLayout(new BoxLayout(chatPanel, BoxLayout.Y_AXIS)); // Empilement vertical
        chatPanel.setBackground(Color.WHITE);
        
        // Ajout d'un "Glue" en bas pour pousser les messages vers le haut si peu de messages
        // (Optionnel, dépend du goût, ici je laisse standard)

        scrollPane = new JScrollPane(chatPanel);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setBorder(null); // Enlever la bordure moche du scrollpane

        // --- ZONE DE SAISIE (SUD) ---
        JPanel inputPanel = new JPanel(new BorderLayout(10, 10));
        inputPanel.setBorder(new EmptyBorder(10, 10, 10, 10)); // Marges
        inputPanel.setBackground(new Color(245, 245, 245));

        JTextField mField = new JTextField();
        mField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        
        JButton sendButton = new JButton("Envoyer");
        sendButton.setBackground(MY_BG_COLOR);
        sendButton.setForeground(Color.WHITE);
        sendButton.setFocusPainted(false);
        sendButton.setFont(new Font("SansSerif", Font.BOLD, 12));

        inputPanel.add(mField, BorderLayout.CENTER);
        inputPanel.add(sendButton, BorderLayout.EAST);

        sendButton.addActionListener(e -> {
            if(!mField.getText().trim().isEmpty()) {
                sendMessage(mField.getText());
                mField.setText("");
            }
        });
        
        // Permet d'envoyer avec la touche Entrée
        mField.addActionListener(e -> {
             if(!mField.getText().trim().isEmpty()) {
                sendMessage(mField.getText());
                mField.setText("");
            }
        });

        getContentPane().add(scrollPane, BorderLayout.CENTER);
        getContentPane().add(inputPanel, BorderLayout.SOUTH);

        // --- CHARGEMENT HISTORIQUE ---
        loadHistory();

        pack();
    }

    private void loadHistory() {
        ResultSet rs = Databasesql.selectDiscussion(contactId);
        try {
            while (rs.next()) {
                String expediteur = rs.getString("expediteur");
                String message = rs.getString("contenu");
                
                // Récupération du timestamp si dispo dans la DB (sinon heure actuelle par défaut)
                // Assumons que vous pouvez récupérer l'heure, sinon on met null pour l'instant
                String timeStr = rs.getString("date_envoi"); 
                LocalTime time = LocalTime.parse(timeStr);
                // LocalTime time = LocalTime.now(); // Placeholder si pas de colonne heure dans votre selectDiscussion

                boolean isMe = expediteur.equals("user");
                addBubble(message, time, isMe);
            }
            rs.getStatement().getConnection().close();
            scrollToBottom();
        } catch (SQLException e) {
            LOGGER.error("Problème chargement historique : {}", e.getMessage());
        }
    }

    private void sendMessage(String text) {
        LocalTime now = LocalTime.now();
        
        // 1. Sauvegarde DB
        Databasesql.insertDiscussion(contactId, "user", text, now);

        // 2. Affichage GUI
        addBubble(text, now, true);

        // 3. Envoi Réseau
        try {
            Contact contact = DatabaseContactList.getContact(contactId);

            ThreadManager.startThread(() -> TcpManager.runClientTcp(contact.getIpAddress(), text));
        } catch (Exception e) {
            LOGGER.error("Erreur récupération contact : {} ", e.getMessage());
        }
    }

    @Override
    public void updateData(String message) {
        // Appelé quand on reçoit un message
        // SwingUtilities.invokeLater assure que l'UI est modifiée dans le bon Thread
        SwingUtilities.invokeLater(() -> {
            addBubble(message, LocalTime.now(), false);
        });
        
        LocalTime timestamp = LocalTime.now();
        Databasesql.insertDiscussion(contactId, "autre", message, timestamp);
    }

    /**
     * Méthode principale pour ajouter une bulle visuelle
     */
    private void addBubble(String message, LocalTime time, boolean isMe) {
        JPanel rowPanel = new JPanel();
        rowPanel.setLayout(new BoxLayout(rowPanel, BoxLayout.X_AXIS));
        rowPanel.setBackground(Color.WHITE); // Fond du container global
        rowPanel.setBorder(new EmptyBorder(5, 10, 5, 10)); // Espacement entre les messages

        // Création de la bulle
        BubblePanel bubble = new BubblePanel(message, time, isMe);

        if (isMe) {
            // Alignement à droite : Glue à gauche + Bulle
            rowPanel.add(Box.createHorizontalGlue());
            rowPanel.add(bubble);
        } else {
            // Alignement à gauche : Bulle + Glue à droite
            rowPanel.add(bubble);
            rowPanel.add(Box.createHorizontalGlue());
        }

        chatPanel.add(rowPanel);
        
        // Rafraichir l'affichage
        chatPanel.revalidate();
        chatPanel.repaint();
        scrollToBottom();
    }

    private void scrollToBottom() {
        SwingUtilities.invokeLater(() -> {
            JScrollBar vertical = scrollPane.getVerticalScrollBar();
            vertical.setValue(vertical.getMaximum());
        });
    }

    @Override
    public String getWindowId() {
        return this.contactId.toString();
    }

    // --- CLASSE INTERNE POUR DESSINER LA BULLE ---
    private class BubblePanel extends JPanel {
        private final boolean isMe;

        public BubblePanel(String message, LocalTime time, boolean isMe) {
            this.isMe = isMe;
            
            setOpaque(false);
            setLayout(null); // On utilise null layout pour contrôler nous-mêmes les positions

            // 1. Configuration de la zone de texte
            JTextArea textArea = new JTextArea(message);
            textArea.setWrapStyleWord(true);
            textArea.setLineWrap(true);
            textArea.setOpaque(false);
            textArea.setEditable(false);
            textArea.setFont(new Font("SansSerif", Font.PLAIN, 13));
            textArea.setForeground(isMe ? MY_TEXT_COLOR : OTHER_TEXT_COLOR);

            // 2. Configuration de l'heure
            JLabel timeLabel = new JLabel(time.format(DateTimeFormatter.ofPattern("HH:mm")));
            timeLabel.setFont(new Font("SansSerif", Font.PLAIN, 10));
            timeLabel.setForeground(isMe ? new Color(230, 230, 230) : Color.GRAY);
            timeLabel.setHorizontalAlignment(SwingConstants.RIGHT);

            // 3. CONSTANTES DE DIMENSIONS
            int MAX_W = 280;            // Largeur max de la bulle
            int PADDING_TXT = 10;       // Marge interne texte
            int GAP_TIME = 15;          // Espace pour l'heure en hauteur

            // 4. CALCUL DE LA TAILLE OPTIMALE
            // On mesure la largeur brute du texte sur une seule ligne
            FontMetrics fm = getFontMetrics(textArea.getFont());
            int textWidthRaw = fm.stringWidth(message);

            // La largeur de la bulle est le min entre (texte + marges) et (MAX_W)
            // On ajoute un peu de marge (30px) pour ne pas coller aux bords
            int bubbleWidth = Math.min(textWidthRaw + 30, MAX_W); 
            
            // Sécurité pour ne pas avoir une bulle minuscule vide
            bubbleWidth = Math.max(bubbleWidth, 60);

            // Maintenant qu'on a la largeur, on doit deviner la hauteur nécessaire pour le texte.
            // Astuce : on force la taille du textArea pour qu'il calcule ses retours à la ligne
            textArea.setSize(new Dimension(bubbleWidth - (PADDING_TXT * 2), Short.MAX_VALUE));
            int textHeight = textArea.getPreferredSize().height;

            // Hauteur totale = hauteur texte + espace heure + marges verticales (20px)
            int bubbleHeight = textHeight + GAP_TIME + 20;

            // 5. POSITIONNEMENT DES COMPOSANTS (x, y, width, height)
            // Texte centré avec padding
            textArea.setBounds(PADDING_TXT, PADDING_TXT, bubbleWidth - (PADDING_TXT * 2), textHeight);
            
            // Heure placée en bas à droite
            // Largeur de l'heure estimée à 40px
            timeLabel.setBounds(bubbleWidth - 50, bubbleHeight - 20, 40, 15);

            add(textArea);
            add(timeLabel);

            // 6. APPLIQUER LA TAILLE AU PANNEAU
            // C'est ça qui permet au parent de savoir que la bulle est petite !
            setPreferredSize(new Dimension(bubbleWidth, bubbleHeight));
            setMinimumSize(new Dimension(bubbleWidth, bubbleHeight));
            setMaximumSize(new Dimension(bubbleWidth, bubbleHeight));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(isMe ? MY_BG_COLOR : OTHER_BG_COLOR);
            
            // On dessine le fond arrondi qui prend toute la taille définie plus haut
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);

            g2.dispose();
            super.paintComponent(g);
        }
    }
}