package fr.insa.gei.application.databases;

import java.util.ArrayList;
import java.util.List;

import fr.insa.gei.application.People_Manager.User_Manager.Contact;

public class DatabaseContactList {

    
    private static List<Contact> contactList = new ArrayList<>();

    public static List<Contact> getContactList() {
        return contactList;
    }

    public static void setContactList(List<Contact> contactList) {
        DatabaseContactList.contactList = contactList;
    }

    
}
