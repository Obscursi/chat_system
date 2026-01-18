package fr.insa.gei.application.network.Handler;

import javax.xml.crypto.Data;

//import fr.insa.gei.application.People_Manager.Contact_Manager.ContactManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import fr.insa.gei.application.Main;
import fr.insa.gei.application.People.Contact.Contact;
import fr.insa.gei.application.People.Contact.ContactNotFound;
import fr.insa.gei.application.People.User.User;
import fr.insa.gei.application.databases.DatabaseContactList;
import fr.insa.gei.application.network.Udp.UdpSender;
import fr.insa.gei.application.network.messages.GenerateMessages;
import fr.insa.gei.application.network.messages.Message;

/**
 * Incoming message handler that parses and processes discovery/connection messages.
 *
 * <p>Messages are expected to follow a colon-separated format:
 * command:name:address:port (at least indices 0..2 are used by this class).
 * Typical commands handled: "Connect", "Ack", "Reject", "Disconnect".</p>
 *
 * <p>This class splits the raw message on construction and exposes an
 * analyse(user) method that dispatches to specific handlers.</p>
 *
 * @since 1.0
 */
public class GestionMessagesUdp {
    /**
     * Raw message received from the network.
     *
     * <p>Example: "Connect:Alice:192.168.1.10:12345"</p>
     */
    public String message;

    /**
     * Tokenized message produced by splitting {@link #message} on ':'.
     * Indices used:
     * 0 = command, 1 = name, 2 = ip (or sender address), 3 = port (optional).
     */
    private final String[] splitMessage;

    private final Contact contact;

    private static final Logger LOGGER = LogManager.getLogger(GestionMessagesUdp.class);

    /**
     * Construct a handler for the given raw message.
     *
     * @param rawMessage the raw colon-separated message (must not be null)
     */
    public GestionMessagesUdp(String rawMessage) {
        message = rawMessage;
        splitMessage = message.split(":");
        contact=new Contact(rawMessage); //we generate a contact based on the received message
    }

    /**
     * Analyse the parsed message and perform the appropriate action for the given user.
     *
     * <p>If the message appears to originate from the local address (tools.address)
     * it is ignored. Otherwise the command token at {@code splitMessage[0]} is used to
     * dispatch to the Connect/Ack/Reject/Disconnect handlers.</p>
     * @throws AssertionError if an unknown command is received (indicates protocol mismatch)
     */
    public void analyse() {

        Message receivedMessage = GenerateMessages.getMessageFromString(message);
        LOGGER.info("We are receive a message from the user with id : " + receivedMessage.getAuthorId() + " the message type is : " + receivedMessage.getType() + " at the time : " + receivedMessage.getTimestamp() + " and his ip address is : " + contact.getIpAddress());

        // Ignore messages that originate from this machine to avoid processing our own broadcasts.
        /*if (splitMessage[2].equals(GenerateMessages.address)) { //il faudra changer ça idéalement parce que c'est confus. Pourquoi GenerateMessages.adress ? c'est parce que c'est lui a notre adresse IP mais bon c'est bizarre
            return;
        }*/

        // Dispatch based on the command token.
        switch (splitMessage[0]) {
            case "Connect" -> {
                if (User.INSTANCE.getIsConnected()){ //we are not concerned by those messages if we're not connected
                    Connect();
                }
            }

            case "Ack" -> {
                Ack();
            }

            case "Reject" -> {
                Reject();
            }

            case "Disconnect" -> {
                if (User.INSTANCE.getIsConnected()){ //we are not concerned by those messages if we're not connected
                    Disconnect();
                }
            }

            case "tcpConnection"-> {
                //message type "tcpConnection" handled by runServerTcp. So if we are here => error
                LOGGER.error("Error: received a tcpConnection message in UDP listener analyse function");
            }

            default -> LOGGER.error("Wrong Type for the last receive message");
        }

    }

    /**
     * Handle a Connect request from a remote peer.
     *
     * <p>Behaviour:
     * - If the requested name equals the user's name or the name already
     *   exists in the contact list, reply with "Reject" to the sender.
     * - Otherwise reply with "Ack", add the sender to contacts and print the contact list.</p>
     */
    private void Connect() {


        // If the name is ours or already present in contacts, refuse the connection.
        if (splitMessage[1].equals(User.INSTANCE.getName()) || DatabaseContactList.isNameOfContactIn(contact.getName())) {
            try {
                if (DatabaseContactList.isContactIn(contact.getContactId()) == true) {
                    if (splitMessage[1].equals(DatabaseContactList.getContact(contact.getContactId()).getName())) { 
                        String messageToSend = GenerateMessages.gen_message_udp("Ack");
                        UdpSender.sendMessage(messageToSend, splitMessage[2]);
                        DatabaseContactList.changeNameOfContact(contact.getContactId(), splitMessage[1]); // and change his name in our database
                    }else{
                        String messageToSend = GenerateMessages.gen_message_udp("Reject");
                        // Send rejection to the sender IP (splitMessage[2]).
                        UdpSender.sendMessage(messageToSend, splitMessage[2]);
                    }
                } else { 
                    String messageToSend = GenerateMessages.gen_message_udp("Reject");
                    // Send rejection to the sender IP (splitMessage[2]).
                    UdpSender.sendMessage(messageToSend, splitMessage[2]);
                }
                
            } catch (Exception e) {
                // Intentionally silent: networking failures are not escalated here.
            }

        } else {
            try {

                if (DatabaseContactList.isContactIn(contact.getContactId())){ // we know the contact and we juste haave to tell him he can change his name
                    String messageToSend = GenerateMessages.gen_message_udp("Ack");
                    UdpSender.sendMessage(messageToSend, splitMessage[2]);
                    DatabaseContactList.changeNameOfContact(contact.getContactId(), splitMessage[1]); // and change his name in our database
                }else{
                    // Accept the connection and notify the sender with an Ack.
                    String messageToSend = GenerateMessages.gen_message_udp("Ack");
                    UdpSender.sendMessage(messageToSend, splitMessage[2]);
                    DatabaseContactList.addContact(contact);

                    // Update local contact list wi
                    DatabaseContactList.viewContact();
                }
            } catch (Exception e) {
                // Silent failure handling for network operations.
            }
        }
    }

    /**
     * Handle an Ack response from a remote peer.
     *
     * <p>When receiving an Ack we mark the user as connected, add the
     * sender to the contact list and print the contacts.</p>

     */
    private void Ack() {
        User.INSTANCE.setIsConnected(true);
        DatabaseContactList.addContact(new Contact(message)); 
        //System.out.println("On est co");


        DatabaseContactList.viewContact();
    }

    /**
     * Handle a Reject response from a remote peer.
     *
     * <p>When receiving a Reject we clear current contacts (expecting to rebuild
     * them after a new connection attempt), mark the user as disconnected and
     * request the local user to choose a new name. Then a new broadcast Connect
     * message is sent to the network broadcast address.</p>
     *
     * @param user the local user instance
     */
    private void Reject() {
        // Clear contacts because the remote rejected our name: we will rebuild after reconnect.
        
        DatabaseContactList.emptyContactList();
        Main.app.changeRefuse("Votre pseudo est déjà pris, merci d'en prendre un autre.");
        

        // Mark as disconnected so UI/logic knows we are not connected.
        User.INSTANCE.setIsConnected(false);
    }

    /**
     * Handle a Disconnect notification from a remote peer.
     *
     * <p>Currently this method is a placeholder. Intended behaviour: remove
     * the disconnecting peer from local contact list when implemented.</p>
     */
    private void Disconnect() {

        try {
            DatabaseContactList.disconnectContact(Long.parseLong(splitMessage[4]));
        } catch (ContactNotFound | NumberFormatException e) {
        }
    }

}
