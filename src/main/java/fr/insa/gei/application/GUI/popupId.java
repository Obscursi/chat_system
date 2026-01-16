package fr.insa.gei.application.GUI;


import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import fr.insa.gei.application.People_Manager.User_Manager.User;
import fr.insa.gei.application.network.Contact_Discovery.UdpSender;
import fr.insa.gei.application.network.messages.GenerateMessages;

public class popupId extends JDialog {

    private mainFrame m;
    private static final Logger LOGGER = LogManager.getLogger(popupId.class);
    
    public popupId(mainFrame main, String title, Consumer<String> callback, User user){
        super();
        m = main;

        setUndecorated(true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        
        setAlwaysOnTop(true);

        JPanel content = new JPanel(new BorderLayout());
        content.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 2));
        setContentPane(content);

        JPanel panelCentre = new JPanel(new FlowLayout());
        JLabel label = new JLabel(title);
        JTextField textField = new JTextField(15);
        JButton btnValider = new JButton("Valider");

        panelCentre.add(textField);
        panelCentre.add(btnValider);

        btnValider.addActionListener(e -> {
            String texteSaisi = textField.getText();
            
            if (texteSaisi.length() >= 24){
                main.showError("Erreur de nom", "Votre nom est trop long ! Merci de prendre un nom de moins de 24 charactères.");
                textField.setText("");;
                return;
            }
            
            if (!texteSaisi.isEmpty()) {
                callback.accept(texteSaisi);
                user.setName(texteSaisi);

                try {
                    UdpSender.sendMessage(GenerateMessages.gen_message_udp("Connect"), "255.255.255.255");
                } catch (Exception es) {
                LOGGER.error("Error, sending connect message. Error code : {}", es.getMessage());
                }

                dispose();
                m.setEnabled(true);

            } else {
                JOptionPane.showMessageDialog(this, "Le champ est vide !");
            }
        });

        content.add(label, BorderLayout.NORTH);
        content.add(panelCentre, BorderLayout.CENTER);
        setFocusable(true);

        pack();
        setLocationRelativeTo(main);
        // setVisible(true);

    }

}
