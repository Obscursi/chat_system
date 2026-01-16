package fr.insa.gei.application.network.messages;


import java.net.InetSocketAddress;
import java.net.Socket;
import java.time.LocalTime;
import java.util.concurrent.ThreadLocalRandom;

import fr.insa.gei.application.People_Manager.User_Manager.User;

/**
 * Utility class responsible for constructing and parsing network protocol messages.
 * <p>
 * This class formats data into the colon-separated string format required by the
 * application's communication protocol and parses incoming raw strings back into objects.
 * </p>
 */
public class GenerateMessages {

    /**
     * Stores the last resolved local IP address for external access.
     */
    public static String address;
    
    /**
     * Generates a standard protocol string for UDP broadcasts.
     * <p>
     * The message includes the local user's identity, the resolved local IP address,
     * a randomly assigned port, and the current timestamp.
     * </p>
     *
     * @param type The message type (e.g., "Connect").
     * @return A formatted string: {@code type:name:ip:port:id:timestamp}.
     * @throws Exception If the local IP address cannot be resolved.
     */
    public static String gen_message_udp(String type) throws Exception{

        String res = type;

        Socket socket1 = new Socket();
        socket1.connect(new InetSocketAddress("google.com", 80));
        String addresse = socket1.getLocalAddress().getHostAddress();

        int randomPort = ThreadLocalRandom.current().nextInt(1024, 65001);
        String port = Integer.toString(randomPort);

        address = addresse;
        socket1.close();

        LocalTime timestamp = LocalTime.now(); 

        return res + ":"+ User.INSTANCE.getName() + ":" + addresse + ":" + port + ":" + User.INSTANCE.getId() + ":" + timestamp.getHour() + ":" + timestamp.getMinute() + ":" + timestamp.getSecond(); 
    }

    /**
     * Generates a protocol string specifically for TCP connection negotiation.
     * <p>
     * Unlike the UDP method, this embeds a specific port number required for
     * the TCP handshake process.
     * </p>
     *
     * @param type        The message type (e.g., "tcpConnection").
     * @param portMessage The specific port number to be shared with the remote peer.
     * @return A formatted string including the specified port.
     * @throws Exception If the local IP address cannot be resolved.
     */
    public static String gen_message_for_tcp(String type, int portMessage) throws Exception{

        String res = type;

        Socket socket1 = new Socket();
        socket1.connect(new InetSocketAddress("google.com", 80));
        String addresse = socket1.getLocalAddress().getHostAddress();

        String port = Integer.toString(portMessage);

        address = addresse;
        socket1.close();

        LocalTime timestamp = LocalTime.now();

        return res + ":"+ User.INSTANCE.getName() + ":" + addresse + ":" + port + ":" + User.INSTANCE.getId() + ":" + timestamp.getHour() + ":" + timestamp.getMinute() + ":" + timestamp.getSecond(); 
    }


    /**
     * Parses a raw protocol string into a structured {@link Message} object.
     *
     * @param unparsedMessage The colon-separated string received from the network.
     * @return A {@link Message} object containing the extracted type, author ID, and timestamp.
     */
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