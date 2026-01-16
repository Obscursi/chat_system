package fr.insa.gei.application.People_Manager.User_Manager;

/**
 * Exception thrown when an operation targets a contact that does not exist.
 * <p>
 * This typically occurs when searching for a user ID in the database or
 * active contact list that hasn't been discovered or has been removed.
 * </p>
 */
public class ContactNotFound extends Exception{

    private final long contactId;

    /**
     * Constructs a new exception with the ID of the missing contact.
     *
     * @param contactId The ID that could not be resolved.
     */
    public ContactNotFound(long contactId) {
        this.contactId = contactId;
    }

    /**
     * Returns a string representation of the exception including the missing ID.
     *
     * @return A detailed error message.
     */
    @Override
    public String toString() {
        return "ContactNotFound{" +
                "idOfContact='" + contactId + '\'' +
                '}';
    }
}