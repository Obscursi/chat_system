package fr.insa.gei.application;

import fr.insa.gei.application.People_Manager.Contact_Manager.ContactManager;
import fr.insa.gei.application.People_Manager.User_Manager.Contact;
import fr.insa.gei.application.People_Manager.User_Manager.User;
import fr.insa.gei.application.databases.DatabaseContactList;
import fr.insa.gei.application.network.Contact_Discovery.Udp;
import fr.insa.gei.application.network.messages.GenerateMessages;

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
public class Gestion_r {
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
    private final String[] tab;

    /**
     * Construct a handler for the given raw message.
     *
     * @param m the raw colon-separated message (must not be null)
     */
    public Gestion_r(String m) {
        message = m;
        tab = message.split(":");
    }

    /**
     * Analyse the parsed message and perform the appropriate action for the given user.
     *
     * <p>If the message appears to originate from the local address (tools.address)
     * it is ignored. Otherwise the command token at {@code tab[0]} is used to
     * dispatch to the Connect/Ack/Reject/Disconnect handlers.</p>
     *
     * @param us the local user performing actions in response to the message
     * @throws AssertionError if an unknown command is received (indicates protocol mismatch)
     */
    public void analyse(User us) {

        // Ignore messages that originate from this machine to avoid processing our own broadcasts.
        if (tab[2].equals(GenerateMessages.address)) { //il faudra changer ça idéalement parce que c'est confus. Pourquoi GenerateMessages.adress ? c'est parce que c'est lui a notre adresse IP mais bon c'est bizarre
            return;
        }

        // Dispatch based on the command token.
        switch (tab[0]) {
            case "Connect" -> {
                Connect(us);
            }

            case "Ack" -> {
                Ack(us);
            }

            case "Reject" -> {
                Reject(us);
            }

            case "Disconnect" -> {
                Disconnect();
            }

            default -> throw new AssertionError();
        }

    }

    /**
     * Handle a Connect request from a remote peer.
     *
     * <p>Behaviour:
     * - If the requested name equals the local user's name or the name already
     *   exists in the contact list, reply with "Reject" to the sender.
     * - Otherwise reply with "Ack", add the sender to contacts and print the contact list.</p>
     *
     * @param user the local user instance
     */
    private void Connect(User user) {

        // Debug: print whether the requested name is already known.
        System.out.println(ContactManager.isIn(tab[1]));

        // If the name is ours or already present in contacts, refuse the connection.
        if (tab[1].equals(user.getName()) || ContactManager.isIn(tab[1])) {
            try {
                String m = GenerateMessages.gen_message_udp("Reject", user);
                // Send rejection to the sender IP (tab[2]).
                Udp.sendMessage(m, tab[2]);
            } catch (Exception e) {
                // Intentionally silent: networking failures are not escalated here.
            }

        } else {
            try {
                // Accept the connection and notify the sender with an Ack.
                String m = GenerateMessages.gen_message_udp("Ack", user);
                Udp.sendMessage(m, tab[2]);
                Main.app.addUser(tab[1]);
                javax.swing.SwingUtilities.updateComponentTreeUI(Main.app);
                
                //ContactManager.addContact(tab);
                DatabaseContactList.addContact(new Contact(message)); // à changer avec un contact qui sera une variable de la classe

                // Update local contact list wi
                //ContactManager.viewContact();
                DatabaseContactList.viewContact();
            } catch (Exception e) {
                // Silent failure handling for network operations.
            }
        }
    }

    /**
     * Handle an Ack response from a remote peer.
     *
     * <p>When receiving an Ack we mark the local user as connected, add the
     * sender to the contact list and print the contacts.</p>
     *
     * @param user the local user instance
     */
    private void Ack(User user) {
        user.setIsConnected(true);
        Main.app.addUser(tab[1]);
        //ContactManager.addContact(tab);
        DatabaseContactList.addContact(new Contact(message)); 
        System.out.println("On est co");

        //ContactManager.viewContact();
        DatabaseContactList.viewContact();

        javax.swing.SwingUtilities.updateComponentTreeUI(Main.app);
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
    private void Reject(User user) {
        // Clear contacts because the remote rejected our name: we will rebuild after reconnect.
        
        //ContactManager.emptyHashmap();
        

        // Mark as disconnected so UI/logic knows we are not connected.
        user.setIsConnected(false);
        
        Main.app.change();
        javax.swing.SwingUtilities.updateComponentTreeUI(Main.app);
    }

    /**
     * Handle a Disconnect notification from a remote peer.
     *
     * <p>Currently this method is a placeholder. Intended behaviour: remove
     * the disconnecting peer from local contact list when implemented.</p>
     *
     * @param user the local user instance (not used yet)
     */
    private void Disconnect() {
        Main.app.supprimerUser(tab[1]);
        javax.swing.SwingUtilities.updateComponentTreeUI(Main.app);
    }

}
