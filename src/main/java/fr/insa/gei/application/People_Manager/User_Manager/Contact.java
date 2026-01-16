package fr.insa.gei.application.People_Manager.User_Manager;

import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 * Represents a remote user (peer) discovered on the network.
 * <p>
 * This class holds all necessary information to communicate with a remote user,
 * including their name, IP address, connection port, and unique ID.
 * </p>
 */
public class Contact { 

    private String name;

    private String  ipAddress;

    private String tcpPort; 

    private long contactId;

    private boolean isConnected = true; //we create a contact if we receive a message from him, therefore he is connected by default

    /**
     * Constructs a Contact object by parsing a raw protocol string.
     * <p>
     * The input string is expected to follow a specific format (colon-separated values)
     * received via network broadcasts (e.g., discovery messages).
     * </p>
     *
     * @param representationOfContact The raw string containing name, IP, port, and ID.
     */
    public Contact(String representationOfContact) {
        String[] parsedContact = representationOfContact.split(":");
        this.name=parsedContact[1];
        this.ipAddress=parsedContact[2];
        this.tcpPort=parsedContact[3];
        this.contactId=Long.parseLong(parsedContact[4]);
    }

    /**
     * Retrieves the display name of the contact.
     *
     * @return The contact's name.
     */
    public String getName() {
        return name;
    }

    /**
     * Updates the contact's name.
     *
     * @param name The new name to assign.
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Retrieves the IP address as a String.
     *
     * @return The IP address string (e.g., "192.168.1.5").
     */
    public String getIpAddress() {
        return ipAddress;
    }

    /**
     * Retrieves the IP address as an {@link InetAddress} object.
     * <p>
     * Useful for networking methods that require an InetAddress object rather than a String.
     * </p>
     *
     * @return The resolved InetAddress.
     * @throws RuntimeException If the IP address string cannot be resolved.
     */
    public InetAddress getInetAddress() {
        try {
            InetAddress ipInetAddress = InetAddress.getByName(ipAddress);
            return ipInetAddress;
        } catch (UnknownHostException e) {
            throw new RuntimeException("Impossible to convert the IP");
        }
    }

    /**
     * Updates the IP address of the contact.
     *
     * @param ipAddress The new IP address string.
     */
    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    /**
     * Retrieves the TCP port as a String.
     *
     * @return The port number string.
     */
    public String getTcpPort() {
        return tcpPort;
    }

    /**
     * Retrieves the TCP port as an integer.
     * <p>
     * Helper method for socket operations requiring an int.
     * </p>
     *
     * @return The port number.
     */
    public int getTcpPortInt() {
        return Integer.parseInt(tcpPort);
    }

    /**
     * Updates the TCP port associated with this contact.
     *
     * @param tcpPort The new port number string.
     */
    public void setTcpPort(String tcpPort) {
        this.tcpPort = tcpPort;
    }

    /**
     * Retrieves the unique identifier of the contact.
     *
     * @return The contact's ID.
     */
    public long getContactId() {
        return contactId;
    }

    /**
     * Sets the unique identifier for the contact.
     *
     * @param contactId The new ID.
     */
    public void setContactId(long contactId) {
        this.contactId = contactId;
    }

    /**
     * Checks if the contact is currently online.
     *
     * @return {@code true} if connected; {@code false} otherwise.
     */
    public boolean getIsConnected() {
        return isConnected;
    }

    /**
     * Updates the connection status of the contact.
     *
     * @param isConnected The new status.
     */
    public void setIsConnected(boolean isConnected) {
        this.isConnected = isConnected;
    }
}