package fr.insa.gei.application.network.Contact_Discorvery;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;

/**
 * Utility class for sending UDP discovery messages.
 *
 * <p>This class provides a simple helper to send the provided name as a UDP payload
 * to a given IP address. The current implementation:
 * - binds the local socket to port 12346,
 * - sends the packet to destination port 12345,
 * - encodes the payload using UTF-8,
 * - logs errors to standard output but does not throw exceptions.</p>
 *
 * @since 1.0
 */
public class udp {

    /**
     * Send a UDP message containing the specified name to the given IP address.
     *
     * <p>The method creates a DatagramSocket bound to local port 12346, constructs a
     * DatagramPacket containing the UTF-8 bytes of {@code name}, and sends it to the
     * destination {@code IP} on port 12345. Any network errors are caught and logged.</p>
     *
     * @param name the text payload to send (the contact name). Should not be null.
     * @param IP the destination IP address as a string (e.g. "192.168.1.255").
     */
    public static void sendMessage(String name, String IP) {
        DatagramSocket socket = null;
        try {
            // bind the sender socket to a fixed local port (12346)
            socket = new DatagramSocket(12346);
        } catch (SocketException e) {
            // Log the socket creation failure. We return early because socket is required for sending.
            System.out.println("SocketException catch for the sender socket !");
        }
        
        // If the socket was not created, exit the method to avoid NullPointerException.
        if (socket == null) {
            return;
        }
        
        // Prepare the message payload: the contact name as UTF-8 bytes.
        String texte = name;
        byte[] buf = texte.getBytes(StandardCharsets.UTF_8);
            
        // receiverInetAddress will hold the parsed InetAddress for the destination IP.
        // In the future, consider resolving an appropriate network interface for broadcasts.
        InetAddress receiverInetAddress = null;

        try {
            receiverInetAddress = InetAddress.getByName(IP);
        } catch (UnknownHostException e) {
            // Log resolution error and return: we cannot send without a valid destination address.
            System.out.println("UnknownHostException catched !");
            socket.close();
            return;
        }

        // Destination port used by the application for discovery messages.
        int receiverPort = 12345;
        DatagramPacket outPacket = new DatagramPacket(buf, buf.length, receiverInetAddress, receiverPort); 

        try {
            // Send the UDP packet. Any IO errors are logged.
            socket.send(outPacket);
        } catch (IOException e) {
            System.out.println("We catched and exception for socket.send !");
        }
        
        // Always close the socket to free the local port and resources.
        socket.close();
    }


}