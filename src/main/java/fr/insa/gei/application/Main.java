package fr.insa.gei.application;

import java.io.IOException;
import java.net.InetAddress;

import fr.insa.gei.application.GUI.mainFrame;
import fr.insa.gei.application.People_Manager.User_Manager.User;
import fr.insa.gei.application.network.Contact_Discovery.UdpListener;
import fr.insa.gei.application.network.manager.ThreadManager;

public class Main {

    public static mainFrame app;

    /**
     * Application main method.
     *
     * <p>Creates the local user, starts the UDP listener thread and broadcasts
     * a Connect message. It also prompts for the local user name and rebroadcasts
     * Connect after the name is set.</p>
     *
     * @param args command line arguments (unused)
     * @throws IOException if an IO error occurs during startup (not typically propagated)
     */
    public static void main(String[] args) throws IOException {
        UdpListener serverThread = new UdpListener();

        serverThread.addObserver(new UdpListener.Observer() {
            @Override
            public void handle(InetAddress address, int numPort){ //on utilise pas l'@ IP pour l'instant
                System.out.println("\n\n\n");
                System.out.println("entrée dans l'observer : ");
                Thread threadDiscussion = ThreadManager.addDiscussionServerThread(numPort);//créer un nouveau thread avec l'aide de ThreadManager
                //ce nouveau thread envoie un msg sur le port spécifié et l'adresse IP
                //ils peuvent discutter trql, chacun a l'@ IP et le port de l'autre
            }
        });
        
        // Start the listener thread to receive discovery messages.
        serverThread.start(); // normally starts a new thread, not the current one

        String myAddress = "10.1.5.79";
        System.out.println("main adress à laquelle j'envoie " + myAddress);
        Thread threadServer=ThreadManager.addDiscussionClientThread(myAddress,9999,"siuuuuuuuuuuu\n");

        javax.swing.SwingUtilities.invokeLater(() -> {
            app = new mainFrame(User.INSTANCE);
            app.setVisible(true);
        });

    }
}
