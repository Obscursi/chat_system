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

public class DatabaseContactList {

    private static final Logger LOGGER = LogManager.getLogger(DatabaseContactList.class);

    private static int numberOfContactsConnected = 0;
    
    private static List<Contact> contactList = new CopyOnWriteArrayList<>(); //not an ArrayList for the ThreadSafety

    public static Contact getContact (long contactId) throws ContactNotFound{

        for (Contact contact : contactList) {
            if (contact.getContactId()==contactId){
                return contact;
            }
        }
        throw new ContactNotFound(contactId);
    }

    public static void addContact(Contact contact){
        numberOfContactsConnected++;
        contactList.add(contact);
        Main.app.addContact(contact.getName(), contact.getContactId());
        Main.app.addNotification("Ajout d'un nouveau contact : " + contact.getName());
        Main.app.revalidate();
        Main.app.repaint();
    }


    public static void disconnectContact(long contactId) throws ContactNotFound {

        Iterator<Contact> iterator = contactList.iterator();

        while (iterator.hasNext()) {
            Contact contact = iterator.next();

            if (contact.getContactId() == contactId) {
                contact.setIsConnected(false);
                numberOfContactsConnected--;
                Main.app.supprimerContact(contactId);  
                return;                 //to avoid looking at the entire list
            }
        }

        
        throw new ContactNotFound(contactId);
    }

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
                Main.app.addNotification("Attention changement de nom !! " + oldName + " --> " + newName);
                Main.app.revalidate();
                Main.app.repaint();
                return;                 //to avoid looking at the entire list
            }
        }

        throw new ContactNotFound(contactId);
    }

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

    public static boolean isContactIn(long contactId){

        for (Contact contact : contactList) {
            if (contact.getContactId()==contactId){
                return true;
            }
        }
        return false;
    }

    public static long getIdViaIp(InetAddress ipAddress) throws ContactNotFound{

        for (Contact contact : contactList) {
            if (contact.getInetAddress().equals(ipAddress)){
                return contact.getContactId();
            }
        }
        throw new ContactNotFound(-1);
    }

    public static boolean isNameOfContactIn(String contactName){

        for (Contact contact : contactList) {
            if (contact.getName().equals(contactName)){
                return true;
            }
        }
        return false;
    }

    public static void viewContact(){

        for (Contact contact : contactList) {
            LOGGER.info(contact);
        }

    }

    public int getNumberOfContactsConnected(){
        return numberOfContactsConnected;
    }

    public static void emptyContactList(){
        contactList=new ArrayList<>();
    }

    
}
