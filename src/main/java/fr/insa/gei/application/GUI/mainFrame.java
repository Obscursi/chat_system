package fr.insa.gei.application.GUI;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;

public class mainFrame extends JFrame{
    /**
     * Create the GUI and show it.  For thread safety,
     * this method should be invoked from the
     * event-dispatching thread.
     */
    private static JPanel contactPanel;

    public  mainFrame(){
        // Create and set up the window.
        setTitle("Chat-System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setPreferredSize(new Dimension(800,500));
        setLayout(new BorderLayout());


        contactPanel = new JPanel(new GridLayout(0,1));
        JScrollPane contact = new JScrollPane(contactPanel);
        getContentPane().add(contact, BorderLayout.CENTER);

        SwingUtilities.invokeLater(() -> {
            // On décale un peu la position pour ne pas être pile au centre
            popupId auto = new popupId(this, "Qui êtes-vous ?", this::traiterDonneesRecues);
            auto.setLocation(this.getX() + 50, this.getY() + 50);
            auto.setVisible(true);
        });
        
        JButton quitButton = new JButton("Quitter");
        JButton changeButton = new JButton("Changer de Pseudo");

        changeButton.addActionListener(e -> change());
        quitButton.addActionListener(e -> quit());

        addUser("name");

        
        JPanel footer = new JPanel(new FlowLayout());

        footer.add(quitButton);
        footer.add(changeButton);

        getContentPane().add(footer, BorderLayout.PAGE_END);

                
        pack();
    }

    private void traiterDonneesRecues(String texte) {
        System.out.println("Donnée reçue : " + texte);
        JLabel name = new JLabel(texte);
        getContentPane().add(name, BorderLayout.NORTH);
        SwingUtilities.updateComponentTreeUI(this);
    }

    private void quit(){
        System.out.println("Goodbye !!");
        //Udp.sendMessage(Messages.gen_message_udp("Disconnect", moi), "255.255.255.255");
        this.dispose();
    }

    private void change(){
        popupId auto = new popupId(this, "Comment voulez-vous vous appeler ?", this::traiterDonneesRecues);
        auto.setLocation(this.getX() + 50, this.getY() + 50);
        auto.setVisible(true);
    }

    public void addUser(String name){

        JButton b = new JButton(name);
        b.addActionListener(e-> {
            chatFrame a = new chatFrame(name);
            a.setVisible(true);
        });
        b.setPreferredSize(new Dimension(100, 100));
        contactPanel.add(b);
        contactPanel.revalidate();
        contactPanel.repaint();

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
