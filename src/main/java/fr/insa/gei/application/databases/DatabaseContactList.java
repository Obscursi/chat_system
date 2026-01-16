package fr.insa.gei.application.databases;

import java.net.InetAddress;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import fr.insa.gei.application.Main;
import fr.insa.gei.application.People_Manager.User_Manager.Contact;
import fr.insa.gei.application.People_Manager.User_Manager.ContactNotFound;

/**
 * Manages the in-memory storage of contacts for the application.
 * <p>
 * This class acts as a central database to store, retrieve, and manage the state
 * of connected users. It also handles synchronization with the user interface
 * when contact details change.
 * </p>
 */
public class DatabaseContactList {

    private static final Logger LOGGER = LogManager.getLogger(DatabaseContactList.class);
    
    /**
     * The thread-safe list of contacts currently managed by the application.
     */
    private static List<Contact> contactList = new CopyOnWriteArrayList<>(); //not an ArrayList for the ThreadSafety

    /**
     * Retrieves a specific contact based on their unique identifier.
     *
     * @param contactId The unique identifier of the contact to retrieve.
     * @return The {@link Contact} object associated with the given ID.
     * @throws ContactNotFound If no contact matches the provided ID in the database.
     */
    public static Contact getContact (long contactId) throws ContactNotFound{

        for (Contact contact : contactList) {
            if (contact.getContactId()==contactId){
                return contact;
            }
        }
        throw new ContactNotFound(contactId);
    }

    /**
     * Registers a new contact in the database and updates the User Interface.
     * <p>
     * This method adds the contact to the internal list, triggers a UI update
     * to display the new user, and issues a system notification.
     * </p>
     *
     * @param contact The {@link Contact} object to add to the database.
     */
    public static void addContact(Contact contact){
        contactList.add(contact);
        Main.app.addContact(contact.getName(), contact.getContactId());
        Main.app.addNotification("New contact added : " + contact.getName());
        Main.app.revalidate();
        Main.app.repaint();
    }


    /**
     * Removes a contact from the active database.
     *
     * @param contactId The unique identifier of the contact to remove.
     * @throws ContactNotFound If the contact to be removed does not exist in the list.
     */
    public static void disconnectContact(long contactId) throws ContactNotFound{

        Iterator<Contact> iterator = contactList.iterator();

        contactList.remove(getContact(contactId));
    }

    /**
     * Updates the display name of an existing contact and refreshes the User Interface.
     * <p>
     * This method ensures the contact exists, updates their name property,
     * and forces the GUI to reflect this change immediately (by removing and re-adding
     * the contact visual element).
     * </p>
     *
     * @param contactId The unique identifier of the contact to update.
     * @param newName   The new name to assign to the contact.
     * @throws ContactNotFound If the contact ID is not found in the database.
     */
    public static void changeNameOfContact(long contactId, String newName) throws ContactNotFound {

        Iterator<Contact> iterator = contactList.iterator();

        while (iterator.hasNext()) {
            Contact contact = iterator.next();

            if (contact.getContactId() == contactId) {
                Long contact_id = contact.getContactId();
                String oldName = contact.getName();
                contact.setName(newName);

                Main.app.supprimerContact(contact_id); //for the gui
                Main.app.addContact(newName, contact_id); //for the gui
                Main.app.addNotification("Warning !! One contact is changing its name :  " + oldName + " --> " + newName);
                Main.app.revalidate();
                Main.app.repaint();
                return;                 //to avoid looking at the entire list
            }
        }

        throw new ContactNotFound(contactId);
    }

    /**
     * Checks if a specific contact is currently marked as connected.
     *
     * @param contactId The unique identifier of the contact to check.
     * @return {@code true} if the contact exists and is connected; {@code false} otherwise.
     * @throws ContactNotFound If the contact ID does not exist in the database.
     */
    public boolean isContactConnected(long contactId) throws ContactNotFound{

        for (Contact contact : contactList) {
            if (contact.getContactId()==contactId && contact.getIsConnected()){
                return true;
            }else if (contact.getContactId()==contactId){
                return false;
            }
        }

        throw new ContactNotFound(contactId);
    }

    /**
     * Verifies if a contact exists in the database.
     *
     * @param contactId The unique identifier to search for.
     * @return {@code true} if the contact is present in the list; {@code false} otherwise.
     */
    public static boolean isContactIn(long contactId){

        for (Contact contact : contactList) {
            if (contact.getContactId()==contactId){
                return true;
            }
        }
        return false;
    }

    /**
     * Resolves a Contact ID based on an IP address.
     *
     * @param ipAddress The {@link InetAddress} associated with the contact.
     * @return The unique identifier of the contact matching the IP address.
     * @throws ContactNotFound If no contact matches the provided IP address.
     */
    public static long getIdViaIp(InetAddress ipAddress) throws ContactNotFound{

        for (Contact contact : contactList) {
            if (contact.getInetAddress().equals(ipAddress)){
                return contact.getContactId();
            }
        }
        throw new ContactNotFound(-1);
    }

    /**
     * Checks if a specific username is already taken by a contact in the database.
     *
     * @param contactName The name to search for.
     * @return {@code true} if a contact with this name exists; {@code false} otherwise.
     */
    public static boolean isNameOfContactIn(String contactName){

        for (Contact contact : contactList) {
            if (contact.getName().equals(contactName)){
                return true;
            }
        }
        return false;
    }

    /**
     * Logs the details of all contacts currently in the database.
     * <p>
     * Used primarily for debugging or monitoring the state of the contact list.
     * </p>
     */
    public static void viewContact(){

        for (Contact contact : contactList) {
            LOGGER.info(contact);
        }

    }

    /**
     * Returns the total number of contacts currently stored in the database.
     *
     * @return The size of the contact list.
     */
    public int getNumberOfContactsConnected(){
        return contactList.size();
    }

    /**
     * Clears all contacts from the database.
     * <p>
     * This resets the internal storage to an empty state.
     * </p>
     */
    public static void emptyContactList(){
        contactList=new ArrayList<>();
    }
    
}