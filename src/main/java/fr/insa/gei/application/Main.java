package fr.insa.gei.application;

import java.io.IOException;

import fr.insa.gei.application.People_Manager.User_Manager.User;
import fr.insa.gei.application.network.Contact_Discovery.Udp;
import fr.insa.gei.application.network.Contact_Discovery.UdpListener;
import fr.insa.gei.application.network.messages.GenerateMessages;

public class Main {

    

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
        
        // Start the listener thread to receive discovery messages.
        serverThread.start(); // normally starts a new thread, not the current one
        
        try {
            // Broadcast initial connect request and then prompt for a name and rebroadcast.
            Udp.sendMessage(GenerateMessages.gen_message_udp("Connect", moi), "255.255.255.255");
            Thread.currentThread();
            Thread.sleep(1000);
            moi.setName();
            Udp.sendMessage(GenerateMessages.gen_message_udp("Connect", moi), "255.255.255.255");
        } catch (Exception e) {
            // Silent handling: startup networking/input failures are not escalated here.
        }

    }
}
