package fr.insa.gei.application.network.messages;


import java.net.InetSocketAddress;
import java.net.Socket;
import java.time.LocalTime;
import java.util.concurrent.ThreadLocalRandom;

import fr.insa.gei.application.People_Manager.User_Manager.User;

/**
 * General-purpose networking utilities used by the application.
 *
 * <p>This class currently provides a helper to generate the protocol message
 * used for discovery (type:name:address:port). It determines the local
 * outbound IP address by opening a short-lived socket to an external host
 * (here "google.com") and reading the local socket address.</p>
 *
 * <p>Note: the class stores the last-resolved local address in the public
 * static field {@link #address} for other modules to consult.</p>
 *
 * @since 1.0
 */
public class GenerateMessages {

    /**
     * Last resolved local IPv4 address used for outgoing connections.
     *
     * <p>Set by {@link #gen_message_udp(String, user)} when it computes the local
     * address. May be null until {@code gen_message_udp} has been called.</p>
     */
    public static String address;
    
    /**
     * Generate a protocol message string for the given message type and user.
     *
     * <p>The produced string uses the colon-separated format expected by the
     * application's discovery protocol:
     * {@code type:name:localAddress:tcpPort}.</p>
     *
     * <p>To determine the local outbound address, this method temporarily
     * connects a socket to an external host and reads the socket's local
     * address. The socket is closed before returning.</p>
     *
     * @param type message type (e.g. "Connect", "Ack", "Reject")
     * @return a colon-separated protocol message ready to be sent over UDP
     * @throws Exception if the temporary socket connection fails or the user
     *                   object does not provide required information
     * @since 1.0
     */
    public static String gen_message_udp(String type) throws Exception{

        // Base message starts with the type token.
        String res = type;

        // Create a short-lived socket to determine the local outbound IP address.
        Socket socket1 = new Socket();

        // Connect to a well-known external host: this does not send application data,
        // it's only used to let the OS choose the outgoing interface/address.
        socket1.connect(new InetSocketAddress("google.com", 80));

        // Read the local address chosen by the OS for that outbound connection.
        String addresse = socket1.getLocalAddress().getHostAddress();

        // Obtain the TCP port where this user is listening (from the user object).
        int randomPort = ThreadLocalRandom.current().nextInt(1024, 65001);
        String port = Integer.toString(randomPort);

        // Store the resolved local address for other modules to consult.
        address = addresse;

        // Close the helper socket to free resources.
        socket1.close();

        LocalTime timestamp = LocalTime.now(); // computers in the network need to be on the same time zone

        // Return the protocol message in the expected format.
        return res + ":"+ User.INSTANCE.getName() + ":" + addresse + ":" + port + ":" + User.INSTANCE.getId() + ":" + timestamp.getHour() + ":" + timestamp.getMinute() + ":" + timestamp.getSecond(); //eventually add nano seconds to differiate 2 time stamps more easily
    }

    public static String gen_message_for_tcp(String type, int portMessage) throws Exception{

        // Base message starts with the type token.
        String res = type;

        // Create a short-lived socket to determine the local outbound IP address.
        Socket socket1 = new Socket();

        // Connect to a well-known external host: this does not send application data,
        // it's only used to let the OS choose the outgoing interface/address.
        socket1.connect(new InetSocketAddress("google.com", 80));

        // Read the local address chosen by the OS for that outbound connection.
        String addresse = socket1.getLocalAddress().getHostAddress();

        // Obtain the TCP port where this user is listening (from the user object).
        String port = Integer.toString(portMessage);

        // Store the resolved local address for other modules to consult.
        address = addresse;

        // Close the helper socket to free resources.
        socket1.close();

        LocalTime timestamp = LocalTime.now(); // computers in the network need to be on the same time zone

        // Return the protocol message in the expected format.
        return res + ":"+ User.INSTANCE.getName() + ":" + addresse + ":" + port + ":" + User.INSTANCE.getId() + ":" + timestamp.getHour() + ":" + timestamp.getMinute() + ":" + timestamp.getSecond(); //eventually add nano seconds to differiate 2 time stamps more easily
    }


    public static Message getMessageFromString(String unparsedMessage){

        String[] splitMessage = unparsedMessage.split(":");

        String type = splitMessage[0];

        int h = Integer.parseInt(splitMessage[5]);
        int m = Integer.parseInt(splitMessage[6]);
        int s = Integer.parseInt(splitMessage[7]);

        long authorId = Long.parseLong(splitMessage[4]);
        
        return new Message(type,authorId,LocalTime.of(h,m,s));
    }
}
