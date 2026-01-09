package fr.insa.gei.application.GUI;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.HashMap;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;

import fr.insa.gei.application.People_Manager.User_Manager.Contact;
import fr.insa.gei.application.People_Manager.User_Manager.User;
import fr.insa.gei.application.databases.Databasesql;
import fr.insa.gei.application.databases.DatabaseContactList;
import fr.insa.gei.application.network.Contact_Discovery.Udp;
import fr.insa.gei.application.network.manager.ThreadManager;
import fr.insa.gei.application.network.messages.GenerateMessages;


public class mainFrame extends JFrame{
    /**
     * Create the GUI and show it.  For thread safety,
     * this method should be invoked from the
     * event-dispatching thread.
     */
    private static JPanel contactPanel;
    private final JLabel name = new JLabel();
    private final HashMap<Long, JButton> mapBoutons = new HashMap<>();
    private final User user;

    public  mainFrame(User moi){
        // Create and set up the window.

        user = moi;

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
            popupId auto = new popupId(this, "Qui êtes-vous ?", this::traiterDonneesRecues, user);
            setEnabled(false);
            auto.setLocation(this.getX() + 50, this.getY() + 50);
            auto.setVisible(true);
        });
        
        JButton quitButton = new JButton("Quitter");
        JButton changeButton = new JButton("Changer de Pseudo");

        changeButton.addActionListener(e -> change());
        quitButton.addActionListener(e -> quit());

        
        JPanel footer = new JPanel(new FlowLayout());

        footer.add(quitButton);
        footer.add(changeButton);

        getContentPane().add(footer, BorderLayout.PAGE_END);

        this.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                quit();
                // C'est ici que vous feriez vos sauvegardes si besoin
            }
        });

                
        pack();
    }

    private void traiterDonneesRecues(String texte){
        System.out.println("Donnée reçue : " + texte);
        name.setText(texte);
        getContentPane().add(name, BorderLayout.NORTH);
        this.revalidate();
        this.repaint();
    }

    private void quit(){
        System.out.println("Goodbye !!");
        try{
            Udp.sendMessage(GenerateMessages.gen_message_udp("Disconnect"), "255.255.255.255");
        }catch(Exception e){}
        this.dispose();
    }

    public void change(){
        contactPanel.removeAll();
        popupId auto = new popupId(this, "Comment voulez-vous vous appeler ?", this::traiterDonneesRecues, this.user);
        setEnabled(false);
        auto.setLocation(this.getX() + 50, this.getY() + 50);
        auto.setVisible(true);
    }

    public void addContact(String contactName, Long contactID){ //On pourra utiliser setname avec les ID quand tous sera fini.

        if (mapBoutons.containsKey(contactID)){
            JButton b = mapBoutons.get(contactID);
            contactPanel.remove(b);
            mapBoutons.remove(contactID);
        }

        
        JButton btn = new JButton("Ouvrir " + contactName);
        Databasesql.createDiscussionTable(contactID);
    
        btn.addActionListener(e -> {
            // 1. Griser le bouton immédiatement
            btn.setEnabled(false);

            try {
                Contact contact = DatabaseContactList.getContact(contactID);
                Thread server = ThreadManager.addDiscussionServerThread(contact.getIpAddress(), contact.getTcpPortInt());

            } catch (Exception r) {

            }
            // 2. Créer et configurer la fenêtre
            JFrame frame = new chatFrame(contactName, contactID);

            
            
            // 3. Ajouter l'écouteur pour réactiver le bouton à la fermeture
            frame.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosed(java.awt.event.WindowEvent e) {
                    // Se déclenche quand la fenêtre est détruite
                    btn.setEnabled(true);
                    WindowManager.unregister(contactID.toString());
                    server.interrupt();
                }
            });
            
            frame.setVisible(true);
        });
        contactPanel.add(btn);
        mapBoutons.put(contactID, btn); 
        contactPanel.revalidate();
        contactPanel.repaint();
    }

    public void supprimerContact(Long contactID) {
        JButton btn = mapBoutons.get(contactID);
        contactPanel.remove(btn);
        mapBoutons.remove(contactID);
        contactPanel.revalidate();
        contactPanel.repaint();
    }
}
