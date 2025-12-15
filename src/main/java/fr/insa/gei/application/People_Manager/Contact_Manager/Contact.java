package fr.insa.gei.application.People_Manager.Contact_Manager;

import java.util.HashMap;
import java.util.Map;

/**
 * Manager for discovered contacts.
 *
 * <p>This class holds a static in-memory map of contacts where the key is the
 * contact endpoint (ip:port) and the value is the contact name. It provides
 * helper methods to add, remove, inspect and reset contacts. The class is
 * intentionally simple and uses static methods/fields for quick access from
 * other parts of the application.</p>
 *
 * @author INSA GEI students
 * @since 1.0
 * @see java.util.HashMap
 */
public class Contact {

    /**
     * Map holding contacts: key = "ip:port", value = contact name.
     *
     * <p>Using a static field for simplicity in this project; consider an
     * instance-based manager if dependency injection or testability is needed.</p>
     */
    private static Map<String,String> contactHashMap = new HashMap<>();
    
    public int getNumberOfContact(){
        return contactHashMap.size();
    }

    /**
     * Add or update a contact from a parsed message array.
     *
     * <p>The expected structure of {@code parseM} is:
     * index 1 = contact name,
     * index 2 = ip address,
     * index 3 = port.</p>
     *
     * <p>If an entry with the same "ip:port" already exists and the name
     * differs, the name is replaced and a notification is printed. If the
     * endpoint is new, it is inserted.</p>
     *
     * @param parsedContact parsed message tokens containing name, ip and port at the expected indices
     * @since 1.0
     */
    public static void addContact(String[] parsedContact) {
        // Build the map key using ip and port from the parsed message.
        String ip = parsedContact[2] + ":" + parsedContact[3];

        // If the endpoint already exists, check if the name changed.
        if (contactHashMap.containsKey(ip)){
            if (!(contactHashMap.get(ip).equals(parsedContact[1]))) {
                String name = contactHashMap.get(ip);

                // Notify about the name change and update the map.
                System.out.println("Changement de Nom !!!! : " + name + " ----> " + parsedContact[1]);
                contactHashMap.replace(ip, parsedContact[1]);
            }
        } else {
            // New contact: put it into the map.
            contactHashMap.put(ip, parsedContact[1]);
        }
    }

    /**
     * Remove a contact using a parsed message array.
     *
     * <p>The method builds the key from parseM[2] (ip) and parseM[3] (port)
     * and removes the corresponding entry from the map if present.</p>
     *
     * @param parseM parsed message tokens containing ip and port at the expected indices
     * @since 1.0
     */
    public static void removeContact(String[] parsedContact) {

        // Compose the endpoint key and remove it from the map.
        String ip = parsedContact[2] + ":" + parsedContact[3];
        contactHashMap.remove(ip);

    }

    /**
     * Print all known contacts to standard output.
     *
     * <p>If the contacts map is empty, a message is printed indicating that no
     * contacts were found. Otherwise each entry is printed as "ip:port => name".</p>
     *
     * @since 1.0
     */
    public static void viewContact() {

        if (!(contactHashMap.isEmpty())) {
            // Iterate keys to display stored contacts.
            for (String key : contactHashMap.keySet()) {
                System.out.println(key + " => " + contactHashMap.get(key));
            }
        } else {
            System.out.println("Aucun contact trouvé");
        }
    }

    /**
     * Check whether a contact name is present in the map.
     *
     * @param nameOfContact the contact name to search for
     * @return {@code true} if the name exists among stored contacts, {@code false} otherwise
     * @since 1.0
     */
    public static boolean isIn(String nameOfContact){
        return contactHashMap.containsValue(nameOfContact);
    }

    /**
     * Clear all stored contacts.
     *
     * <p>Replaces the internal map with a new empty HashMap. This effectively
     * removes all known contacts.</p>
     *
     * @since 1.0
     */
    public static void emptyHashmap(){
        contactHashMap = new HashMap<>();
    }

}




