package fr.insa.gei.application.network.Contact_Discovery;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketException;
import java.util.ArrayList;
import java.util.List;
import java.util.Observer;

import fr.insa.gei.application.Gestion_r;
import fr.insa.gei.application.People_Manager.User_Manager.User;
import fr.insa.gei.application.People_Manager.User_Manager.Contact;
import fr.insa.gei.application.network.messages.GenerateMessages;
import fr.insa.gei.application.network.messages.Message;

    /**
     * Background UDP listener running in its own thread.
     *
     * <p>The listener binds a DatagramSocket to port 12345 and waits for incoming
     * packets. For each received packet it builds a {@code gestion_r} instance
     * and delegates analysis. The listener attempts to avoid processing messages
     * that appear to originate from the local host.</p>
     */


public class UdpListener extends Thread {
        /**
         * Local user instance shared with the listener for dispatching actions.
         */
        private User user;

        /**
         * Create a listener bound to the provided user instance.
         *
         * @param us the local user the listener will use when analysing messages
         */
        public UdpListener (User user){
            this.user = user;
        }

        /**
         * Return the user associated with this listener.
         *
         * @return the local user instance
         */
        public User getUser() {
            return user;
        }

        /** Interface that observers of the UdpListener must implement. */
        public interface Observer {
            /** Method that is called each time a message is received */
            void handle(InetAddress address, int numPort);
        }

        private final List<Observer> observers = new ArrayList<>();

        /** Adds a new observer to the class, for which the handle method will be called for each incoming message. */
        public void addObserver(Observer obs) {
            synchronized (this.observers) {
                this.observers.add(obs);
            }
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

            
                Message receivedMessage = GenerateMessages.getMessageFromString(received);

                Contact contact = new Contact(received); //contact formed by the message received. Only purpose of him is the clarity (we can use getter to get the IpAddress of the contact for example)

                if (receivedMessage.getType().equals("tcpConnection")){ //if the message has this type, then 
                        for (Observer obs : this.observers){
                            obs.handle(contact.getInetAddress(),contact.getTcpPortInt());
                        }
                }
                

                Socket socket1 = new Socket();

                try {
                    // Determine the local outgoing IP by connecting to an external host.
                    socket1.connect(new InetSocketAddress("google.com", 80));
                    String addresse = socket1.getLocalAddress().getHostAddress();
                    socket1.close();

                    // Avoid processing messages that appear to come from ourselves.
                    if (!((senderAddress.toString()).equals("/" + addresse))){ // leading slash in senderAddress.toString()
                        System.out.println("Nous sommes connectés avec l'utilsateur dont l'id est : " + receivedMessage.getAuthorId() + " le type de message est : " + receivedMessage.getType() + " à l'heure : " + receivedMessage.getTimestamp());
                        System.out.println("son adresse IP est : " + senderAddress.toString());
                    }
                    // Delegate message parsing and handling.
                    Gestion_r message = new Gestion_r(received);
                    message.analyse(this.getUser());
                } catch (Exception e){
                    // Silent catch: keep listening even if helper operations fail.
                }

            }
            socket.close();
        }

    }