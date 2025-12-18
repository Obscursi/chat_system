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

public class popupId extends JDialog {
    
    public popupId(mainFrame main, String title, Consumer<String> callback){
        super();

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
            
            if (!texteSaisi.isEmpty()) {
                // C'est ici que la magie opère : on renvoie le texte à l'appelant
                callback.accept(texteSaisi);

                
                // On ferme la fenêtre
                dispose();
                main.setEnabled(true);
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
