package fr.insa.gei.application.People_Manager.User_Manager;

public class ContactNotFound extends Exception{

    private final long contactId;

    public ContactNotFound(long contactId) {
        this.contactId = contactId;
    }

    @Override
    public String toString() {
        return "ContactNotFound{" +
                "idOfContact='" + contactId + '\'' +
                '}';
    }
}
