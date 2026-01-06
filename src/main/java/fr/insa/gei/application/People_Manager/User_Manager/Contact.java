package fr.insa.gei.application.People_Manager.User_Manager;

import java.net.InetAddress;
import java.net.UnknownHostException;


public class Contact extends User { // The only difference between User and Contact : User is us, Contact are the user we are connected to.

    private String name;

    private String  ipAddress;

    private String tcpPort; 

    private long contactId;

    private boolean isConnected = true; //we creat a contact if we receive a message from him, therefor he is connected by default

    public Contact(String representationOfContact) {
        String[] parsedContact = representationOfContact.split(":");
        this.name=parsedContact[1];
        this.ipAddress=parsedContact[2];
        this.tcpPort=parsedContact[3];
        this.contactId=Long.parseLong(parsedContact[4]);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public InetAddress getInetAddress() {
        try {
            InetAddress ipInetAddress = InetAddress.getByName(ipAddress);
            return ipInetAddress;
        } catch (UnknownHostException e) {
            throw new RuntimeException("Impossible de convertir l'IP : " + ipAddress, e);
        }
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public String getTcpPort() {
        return tcpPort;
    }

    public int getTcpPortInt() {
        return Integer.parseInt(tcpPort);
    }

    public void setTcpPort(String tcpPort) {
        this.tcpPort = tcpPort;
    }

    public long getContactId() {
        return contactId;
    }

    public void setContactId(long contactId) {
        this.contactId = contactId;
    }

    public boolean isConnected() {
        return isConnected;
    }

    public void setConnected(boolean isConnected) {
        this.isConnected = isConnected;
    }

    
    
    
}
