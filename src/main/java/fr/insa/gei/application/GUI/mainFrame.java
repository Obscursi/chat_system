package fr.insa.gei.application.GUI;

import java.awt.BorderLayout;
import java.awt.Dimension;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

public class mainFrame extends JFrame{
    /**
     * Create the GUI and show it.  For thread safety,
     * this method should be invoked from the
     * event-dispatching thread.
     */

    private static JTextArea zoneAffichage;

    public  mainFrame(){
        // Create and set up the window.
        setTitle("Chat-System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());


        zoneAffichage = new JTextArea("Les données reçues s'afficheront ici...\n");
        zoneAffichage.setEditable(false);

        add(new JScrollPane(zoneAffichage), BorderLayout.CENTER);

        JLabel emptyLabel = new JLabel("Greetings Swinger");
        emptyLabel.setPreferredSize(new Dimension(800, 500));
        getContentPane().add(emptyLabel, BorderLayout.CENTER);

        SwingUtilities.invokeLater(() -> {
            // On décale un peu la position pour ne pas être pile au centre
            popupId auto = new popupId(this, "Qui êtes-vous ?", this::traiterDonneesRecues);
            auto.setLocation(this.getX() + 50, this.getY() + 50);
            auto.setVisible(true);
        });
    
        
        pack();
        // Display the window.
    }

    private void traiterDonneesRecues(String texte) {
        System.out.println("Donnée reçue : " + texte);
        zoneAffichage.append("• Reçu : " + texte + "\n");
    }

    public static void main(String[] args) {
        // Schedule a job for the event-dispatching thread:
        // creating and showing this application's GUI.
        javax.swing.SwingUtilities.invokeLater(() -> {
            mainFrame app = new mainFrame();
            app.setVisible(true);
        });
    }
}
