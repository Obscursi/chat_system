package fr.insa.gei.application.network.Contact_Discovery;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Handles the transmission of UDP packets for contact discovery and status updates.
 * <p>
 * This utility class provides a standardized way to broadcast messages (like "Hello" 
 * or "Disconnect") or send targeted UDP packets to specific IP addresses on the network.
 * </p>
 */
public class UdpSender {

    private static final Logger LOGGER = LogManager.getLogger(UdpSender.class);


    /**
     * Transmits a text-based payload to a specified network destination.
     * <p>
     * This method handles the creation of the socket, the encoding of the message
     * into bytes, and the packet transmission logic. It ensures the message reaches
     * the standard discovery port used by the application ecosystem.
     * </p>
     *
     * @param message The content to be sent (e.g., a JSON string or status code).
     * @param IP      The target IP address (can be a specific IP or a broadcast address).
     */
    public static void sendMessage(String message, String IP) {
        DatagramSocket socket = null;
        try {
            // bind the sender socket to a fixed local port (12346)
            socket = new DatagramSocket(12346);
        } catch (SocketException e) {
            // Log the socket creation failure. We return early because socket is required for sending.
            LOGGER.info("SocketException catch for the sender socket !");
        }
        
        // If the socket was not created, exit the method to avoid NullPointerException.
        if (socket == null) {
            return;
        }
        
        // Prepare the message payload: the contact message as UTF-8 bytes.
        String texte = message;
        byte[] buf = texte.getBytes(StandardCharsets.UTF_8);
            
        // receiverInetAddress will hold the parsed InetAddress for the destination IP.
        InetAddress receiverInetAddress = null;

        try {
            receiverInetAddress = InetAddress.getByName(IP);
        } catch (UnknownHostException e) {
            // Log resolution error and return: we cannot send without a valid destination address.
            LOGGER.error("UnknownHostException catched ! Error code : {}", e.getMessage());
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
            LOGGER.error("We catched and exception for socket.send ! Error code : {}", e.getMessage());
        }
        
        // Always close the socket to free the local port and resources.
        socket.close();
    }
}