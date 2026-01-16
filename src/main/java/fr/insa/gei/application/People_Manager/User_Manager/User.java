package fr.insa.gei.application.People_Manager.User_Manager;

import java.net.NetworkInterface;
import java.util.Enumeration;
import java.util.concurrent.ThreadLocalRandom;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Representation of a local application user using the Singleton Enum pattern.
 */
public enum User { //enum is threadsafe by nature

    
    INSTANCE;

    /**
    * TCP listening port for this user, represented as a string for simplicity.
    */
    int nombreAleatoire = ThreadLocalRandom.current().nextInt(1024, 65001);
    private String tcpPort = Integer.toString(nombreAleatoire);
    
    /**
    * Connection state: true when the local user is considered connected.
    */
    private boolean isConnected = false;

    /**
    * The display name of the user. Non-empty string once constructed.
    */
    private String name;
    
    /**
    * Unique id based on the MAC address
    */
    private final long userId = generateUserId();

    private static final Logger LOGGER = LogManager.getLogger(User.class);


    // --- Getters & Setters (Thread-Safe) ---

    public synchronized String getName() {
        return name;
    }

    public synchronized void setName(String nameString) {
        this.name = nameString;
    }

    public synchronized boolean getIsConnected() {
        return isConnected;
    }

    public synchronized void setIsConnected(boolean isConnected) {
        this.isConnected = isConnected;
    }

    public long getId() { // no synchronized because userId is not changed
        return userId;
    }

    public synchronized String getTcpPort() {
        return tcpPort;
    }

    public synchronized void setTcpPort(String tcpPort) {
        this.tcpPort = tcpPort;
    }


    private long macToLong(byte[] mac) {
        long result = 0;
        for (byte b : mac) {
            result = (result << 8) | (b & 0xFF);
        }
        return result;
    }

        /**
     * generate the Unique Id of the user via the MAC address
     */
    private long generateUserId(){
        try {
            Enumeration<NetworkInterface> interfaces =
                    NetworkInterface.getNetworkInterfaces();

            if (interfaces.hasMoreElements()) {
                NetworkInterface ni = interfaces.nextElement();
                byte[] mac = ni.getHardwareAddress();

                if (mac != null || macToLong(mac)!=0) {
                    return macToLong(mac);
                }
            }
        } catch (Exception e) {
            LOGGER.error("Erreur dans generateUserId() code : {}",e.getMessage());
        }
        
        LOGGER.error("Aucune adresse MAC trouvée !!");
        return 0;

    }
}