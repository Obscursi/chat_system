package fr.insa.gei.application.People_Manager.User_Manager;

import java.net.NetworkInterface;
import java.util.Enumeration;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Represents the current local user of the application.
 * <p>
 * This class uses the Singleton pattern (via Enum) to ensure that only one
 * instance of the local user identity exists throughout the application lifecycle.
 * It maintains the user's state (name, connection status) and hardware-based identity.
 * </p>
 */
public enum User { //enum is threadsafe by nature

    /**
     * The single instance of the local user.
     */
    INSTANCE;

    /**
    * TCP listening port for this user, represented as a string for simplicity.
    */
    private String tcpPort; 
    
    /**
    * Connection state: true when the local user is considered connected.
    */
    private boolean isConnected = false;

    private final long userId = generateUserId();

    /**
    * The display name of the user. Non-empty string once constructed.
    */
    private String name;

    private static final Logger LOGGER = LogManager.getLogger(User.class);


    // --- Getters & Setters (Thread-Safe) ---

    /**
     * Retrieves the current display name of the local user.
     *
     * @return The username string.
     */
    public synchronized String getName() {
        return name;
    }

    /**
     * Updates the display name of the local user.
     * <p>
     * This is typically called during the initial setup or when the user
     * chooses to change their nickname via the dashboard.
     * </p>
     *
     * @param nameString The new name to assign.
     */
    public synchronized void setName(String nameString) {
        this.name = nameString;
    }

    /**
     * Checks if the local user is currently broadcast as "online".
     *
     * @return {@code true} if connected; {@code false} otherwise.
     */
    public synchronized boolean getIsConnected() {
        return isConnected;
    }

    /**
     * Updates the online status of the local user.
     *
     * @param isConnected {@code true} to mark as online, {@code false} for offline.
     */
    public synchronized void setIsConnected(boolean isConnected) {
        this.isConnected = isConnected;
    }

    /**
     * Retrieves the unique identifier of the local user.
     * <p>
     * This ID is immutable and generated based on the machine's MAC address
     * to ensure uniqueness across the network.
     * </p>
     *
     * @return The long integer representing the User ID.
     */
    public long getId() { // no synchronized because userId is not changed
        return userId;
    }

    /**
     * Gets the port number currently used for TCP connections.
     *
     * @return The port number as a String.
     */
    public synchronized String getTcpPort() {
        return tcpPort;
    }

    /**
     * Sets the port number used for incoming TCP connections.
     *
     * @param tcpPort The port number to store.
     */
    public synchronized void setTcpPort(String tcpPort) {
        this.tcpPort = tcpPort;
    }


    /**
     * Converts a MAC address byte array into a long integer.
     * <p>
     * Helper method used during ID generation.
     * </p>
     *
     * @param mac The byte array representing the hardware address.
     * @return The numeric representation of the MAC address.
     */
    private long macToLong(byte[] mac) {
        long result = 0;
        for (byte b : mac) {
            result = (result << 8) | (b & 0xFF);
        }
        return result;
    }

    /**
     * Generates a unique User ID based on the system's network hardware.
     * <p>
     * Iterates through available network interfaces to find a valid MAC address
     * and converts it to a long ID. This provides a persistent identity for the
     * user on this specific machine.
     * </p>
     *
     * @return A long value derived from the MAC address, or 0 if no address is found.
     */
    private long generateUserId() throws RuntimeException{
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) { // On boucle pour trouver la BONNE interfac
                NetworkInterface ni = interfaces.nextElement();
                
                
                if (ni.isLoopback() || !ni.isUp() || ni.isVirtual()) continue; //if not interesting for us (loopback, virtual...)

                byte[] mac = ni.getHardwareAddress();
                if (mac != null && mac.length > 0) {
                    return macToLong(mac);
                }
            }
        } catch (Exception e) {
            LOGGER.error("Error in generateUserId() code : {}",e.getMessage());
            LOGGER.fatal("Failed to initialize local user: {}", e.getMessage());
            System.exit(1);
        }
        
        //if we are here, no interface was found
        LOGGER.error("Adresse MAC introuvable. Un Id aléatoire va être attribué, rendant inutile la sauvegarde des messages après la déconnexion.");
        long randomId = new java.security.SecureRandom().nextLong();
        
        return randomId; // Nécessaire pour compiler, mais jamais atteint à cause du System.exit

    }
}