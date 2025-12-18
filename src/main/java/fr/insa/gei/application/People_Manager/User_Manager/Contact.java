package fr.insa.gei.application.People_Manager.User_Manager;

public class Contact extends User { // The only difference between User and Contact : User is us, Contact are the user we are connected to.

    private String tcpPort = "8888"; 

    private boolean isConnected = false;

    private String name;

    private long contactId = generateUserId();

    public Contact() {
        this.name = User.askForName();
    }

    public Contact(String tcpPort) {
        this.name = User.askForName();
        this.tcpPort = tcpPort;
    }
}
