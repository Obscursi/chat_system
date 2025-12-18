package fr.insa.gei.application.databases;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import fr.insa.gei.application.People_Manager.User_Manager.Contact;
import fr.insa.gei.application.People_Manager.User_Manager.ContactNotFound;

public class DatabaseContactList {

    private static int numberOfContacts = 0;
    
    private static List<Contact> contactList = new ArrayList<>();

    public Contact getContact (long contactId) throws ContactNotFound{

        for (Contact contact : contactList) {
            if (contact.getId()==contactId){
                return contact;
            }
        }
        throw new ContactNotFound(contactId);
    }

    public void addContact(Contact contact){

        numberOfContacts++;
        contactList.add(contact);
    }


    public void removeContact(long contactId) throws ContactNotFound {

        Iterator<Contact> iterator = contactList.iterator();

        while (iterator.hasNext()) {
            Contact contact = iterator.next();

            if (contact.getId() == contactId) {
                iterator.remove();      
                numberOfContacts--;     
                return;                 //to avoid looking at the entire list
            }
        }

        throw new ContactNotFound(contactId);
    }

    public boolean isContactIn(long contactId){

        for (Contact contact : contactList) {
            if (contact.getId()==contactId){
                return true;
            }
        }
        return false;
    }

    public int getNumberOfContacts(){
        return numberOfContacts;
    }

    
}
