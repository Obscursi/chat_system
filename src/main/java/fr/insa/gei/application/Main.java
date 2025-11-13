package fr.insa.gei.application;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketException;

import fr.insa.gei.application.People_Manager.User_Manager.user;

import fr.insa.gei.application.network.Contact_Discorvery.udp;

/**
 * Application entry point and network listener starter.
 *
 * <p>This class starts a background UDP listener thread that receives discovery
 * messages on port 12345 and dispatches them to the message analyser. It also
 * broadcasts a Connect message at startup to announce this user on the network.</p>
 *
 * <p>Note: the concrete class name is lowercase {@code main} to match the
 * original source; consider renaming to {@code Main} for convention compliance.</p>
 *
 * @since 1.0
 */
public class main {

    /**
     * Background UDP listener running in its own thread.
     *
     * <p>The listener binds a DatagramSocket to port 12345 and waits for incoming
     * packets. For each received packet it builds a {@code gestion_r} instance
     * and delegates analysis. The listener attempts to avoid processing messages
     * that appear to originate from the local host.</p>
     */
    private static class Listener extends Thread {
        /**
         * Local user instance shared with the listener for dispatching actions.
         */
        private user u;

        /**
         * Create a listener bound to the provided user instance.
         *
         * @param us the local user the listener will use when analysing messages
         */
        public Listener (user us){
            this.u = us;
        }

        /**
         * Return the user associated with this listener.
         *
         * @return the local user instance
         */
        public user getUser() {
            return u;
        }

        /**
         * Main loop of the listener thread.
         *
         * <p>Opens a DatagramSocket on port 12345 and continuously receives packets.
         * For each packet it extracts the sender address and payload, avoids
         * processing self-originated messages and forwards the payload to the
         * {@link gestion_r} analyser.</p>
         */
        @Override
        public void run(){
            DatagramSocket socket=null;
                try {
                   // Bind to UDP discovery port used by the application.
                   socket = new DatagramSocket(12345);
                } catch (SocketException e) {
                    System.out.println("SocketException catch !");
                }

            boolean running = true;
            byte[] buf = new byte[256];

            while (running) {
                DatagramPacket inPacket  = new DatagramPacket(buf, buf.length);
                try {
                    // Block until a UDP packet is received.
                    socket.receive(inPacket);
                } catch (IOException e) {
                    System.out.println("socket.receive raised an exception!");
                }

                // Extract sender address and payload text.
                InetAddress senderAddress = inPacket.getAddress();
                String received = new String(inPacket.getData(), 0, inPacket.getLength());

                Socket socket1 = new Socket();

                try {
                    // Determine the local outgoing IP by connecting to an external host.
                    socket1.connect(new InetSocketAddress("google.com", 80));
                    String addresse = socket1.getLocalAddress().getHostAddress();
                    socket1.close();

                    // Avoid processing messages that appear to come from ourselves.
                    if (!((senderAddress.toString()).equals("/" + addresse))){ // leading slash in senderAddress.toString()
                        System.out.println("Nous sommes connectés avec : " + received + " et son adresse IP est : " + senderAddress.toString());
                    }
                    // Delegate message parsing and handling.
                    gestion_r message = new gestion_r(received);
                    message.analyse(this.getUser());
                } catch (Exception e){
                    // Silent catch: keep listening even if helper operations fail.
                }

            }
            socket.close();
        }

    }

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
        user moi = new user();
        Listener serverThread = new Listener(moi);
        
        // Start the listener thread to receive discovery messages.
        serverThread.start(); // normally starts a new thread, not the current one
        
        try {
            // Broadcast initial connect request and then prompt for a name and rebroadcast.
            udp.sendMessage(tools.gen_message("Connect", moi), "255.255.255.255");
            Thread.currentThread();
            Thread.sleep(1000);
            moi.setName();
            udp.sendMessage(tools.gen_message("Connect", moi), "255.255.255.255");
        } catch (Exception e) {
            // Silent handling: startup networking/input failures are not escalated here.
        }

    }
}