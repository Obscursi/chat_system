package fr.insa.gei.application;

import java.io.IOException;

import fr.insa.gei.application.GUI.mainFrame;
import fr.insa.gei.application.People_Manager.User_Manager.User;
import fr.insa.gei.application.network.Contact_Discovery.UdpListener;
import fr.insa.gei.application.network.manager.ThreadManager;

import java.util.Observer;
import java.net.InetAddress;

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
        User moi = new User();
        UdpListener serverThread = new UdpListener(moi);

        serverThread.addObserver(new UdpListener.Observer() {
            @Override
            public void handle(InetAddress address, int numPort){
                System.out.println("bouh");
                ThreadManager.addDiscussionClientThread(address,numPort);//créer un nouveau thread avec l'aide de ThreadManager
                //ce nouveau thread envoie un msg sur le port spécifié et l'adresse IP
                //ils peuvent discutter trql, chacun a l'@ IP et le port de l'autre
            }
        });
        
        // Start the listener thread to receive discovery messages.
        serverThread.start(); // normally starts a new thread, not the current one

        InetAddress myAddress = InetAddress.getLocalHost();

        ThreadManager.addDiscussionServerThread(myAddress,8888);

        javax.swing.SwingUtilities.invokeLater(() -> {
            app = new mainFrame(moi);
            app.setVisible(true);
        });

    }
}
