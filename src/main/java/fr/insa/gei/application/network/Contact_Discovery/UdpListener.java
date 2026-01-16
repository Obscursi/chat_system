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

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import fr.insa.gei.application.Gestion_r;
import fr.insa.gei.application.People_Manager.User_Manager.Contact;
import fr.insa.gei.application.network.messages.GenerateMessages;
import fr.insa.gei.application.network.messages.Message;

/**
 * Monitors the network for incoming UDP discovery packets.
 * <p>
 * This component runs in the background to detect presence broadcasts and
 * status updates from other users on the network. It filters out self-generated
 * traffic and dispatches valid messages to the appropriate handlers.
 * </p>
 */
public class UdpListener extends Thread {

        private static final Logger LOGGER = LogManager.getLogger(UdpListener.class);

        /**
         * Initializes the UDP listening thread.
         */
        public UdpListener (){
        }

        /**
         * Defines the contract for components that need to react to network events.
         * <p>
         * Implement this interface to receive notifications when a specific
         * network event (like a TCP connection request) is detected by the listener.
         * </p>
         */
        public interface Observer {
            /** * Triggered when a relevant network message is received. 
             * * @param address The IP address of the sender.
             * @param numPort The port number associated with the request.
             */
            void handle(InetAddress address, int numPort);
        }

        private final List<Observer> observers = new ArrayList<>();

        /**
         * Registers a new observer to receive network event notifications.
         * <p>
         * Allows external components (like the TCP Manager) to subscribe to
         * incoming connection requests detected by this listener.
         * </p>
         * * @param obs The observer instance to register.
         */
        public void addObserver(Observer obs) {
            synchronized (this.observers) {
                this.observers.add(obs);
            }
        }

        /**
         * Executes the continuous listening process.
         * <p>
         * This is the main lifecycle of the thread. It continuously monitors the
         * specific UDP port for incoming packets. When a packet is received, it:
         * 1. Identifies the sender.
         * 2. Ignores messages sent by the local user (loopback filtering).
         * 3. Routes TCP connection requests to registered observers.
         * 4. Delegates general status messages (like name changes or disconnects) 
         * to the logic manager.
         * </p>
         */
        @Override
        public void run(){
            DatagramSocket socket=null;
                try {
                    // Bind to UDP discovery port used by the application.
                    socket = new DatagramSocket(12345);
                } catch (SocketException e) {
                    LOGGER.error("SocketException catch ! FATAL error the port 12345 is not open", e.getMessage());
                    throw new RuntimeException("port UDP 12345 is not open", e);
                }

            boolean running = true;
            byte[] buf = new byte[256];

            while (running) {
                DatagramPacket inPacket  = new DatagramPacket(buf, buf.length);
                try {
                    // Block until a UDP packet is received.
                    socket.receive(inPacket);
                } catch (IOException e) {
                    LOGGER.error("socket.receive raised an exception! Error code : {}", e.getMessage());
                }

                // Extract sender address and payload text.
                InetAddress senderAddress = inPacket.getAddress();
                String received = new String(inPacket.getData(), 0, inPacket.getLength());

            
                Message receivedMessage = GenerateMessages.getMessageFromString(received);

                Contact contact = new Contact(received); //contact formed by the message received. Only purpose of him is the clarity (we can use getter to get the IpAddress of the contact for example)

                Socket socket1 = new Socket();

                try {
                    // Determine the local outgoing IP by connecting to an external host.
                    socket1.connect(new InetSocketAddress("google.com", 80));
                    String addresse = socket1.getLocalAddress().getHostAddress();
                    socket1.close();

                    // Avoid processing messages that appear to come from ourselves.
                    //if (!((senderAddress.toString()).equals("/" + addresse))){ // leading slash in senderAddress.toString()
                    if (!(contact.getIpAddress().equals(addresse))){
                        if (receivedMessage.getType().equals("tcpConnection")){ //if the message has this type, then
                            for (Observer obs : this.observers){
                                obs.handle(contact.getInetAddress(),contact.getTcpPortInt());
                            }
                        }else {
                            LOGGER.info("We are receive a message from the user with id : " + receivedMessage.getAuthorId() + " the message type is : " + receivedMessage.getType() + " at the time : " + receivedMessage.getTimestamp());
                            LOGGER.info("his ip address is : " + senderAddress.toString());
                            // Delegate message parsing and handling.
                            Gestion_r message = new Gestion_r(received);
                            message.analyse();
                        }
                    }
                } catch (Exception e){
                    LOGGER.error("Error while receiving the UDP message. Error code: {}", e.getMessage());
                }

            }
            socket.close();
        }

    }