package fr.insa.gei.application.People_Manager.User_Manager;

import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Representation of a local application user.
 *
 * <p>Holds the user's display name, the TCP port used for direct messages
 * (as a String in this simple project) and a connection flag. This class also
 * provides a console-based helper to prompt the user for a non-empty name.</p>
 *
 * @since 1.0
 */
public class User {
    /**
     * TCP listening port for this user, represented as a string for simplicity.
     */
    private String tcp_port = "8888"; //à mettre en int

    /**
     * Connection state: true when the local user is considered connected.
     */
    private boolean isConnected=false;

    /**
     * The display name of the user. Non-empty string once constructed.
     */
    private String name;

    /**
     * Shared Scanner instance used to read console input.
     *
     * <p>Declared public and static for reuse across the application; closing
     * this scanner will close System.in and is therefore avoided.</p>
     */
    public static final Scanner scanner = new Scanner(System.in);

    /**
     * Default constructor. Prompts the user for a name via console.
     */
    public User (){
        this.name = User.askForName(); 
    }

    /**
     * Constructor with TCP port override. Prompts the user for a name.
     *
     * @param tcp_port string representation of the TCP port to use
     */
    public User (String tcp_port){
        this.name = User.askForName();
        this.tcp_port=tcp_port;
    }

    /**
     * Retrieve the user's display name.
     *
     * @return current user name (non-null, non-empty)
     */
    public String getName() {
        return name;
    }

    /**
     * Prompt the console for a new name and assign it to this user.
     *
     * <p>This method delegates to {@link #askForName()} which enforces a
     * non-empty response.</p>
     */
    public void setName() {
        this.name = User.askForName();
    }

    /**
     * Get the connection state.
     *
     * @return true if the user is marked as connected
     */
    public boolean getIsConnected() {
        return isConnected;
    }

    /**
     * Set the connection state of this user.
     *
     * @param isConnected new connection state
     */
    public void setIsConnected(boolean isConnected) {
        this.isConnected = isConnected;
    }

    /**
     * Get the TCP port used by this user as string.
     *
     * @return tcp port string
     */
    public String getTcp_port() {
        return tcp_port;
    }

    /**
     * Set the TCP port used by this user.
     *
     * @param tcp_port new TCP port as string
     */
    public void setTcp_port(String tcp_port) {
        this.tcp_port = tcp_port;
    }

    /**
     * Prompt the console repeatedly until a non-empty name is provided.
     *
     * <p>This method prints prompts and error messages to standard output
     * and returns the first non-empty line read from System.in. It catches
     * {@link NoSuchElementException} raised by the scanner and asks again.</p>
     *
     * @return the user-provided non-empty name
     */
    public static String askForName() {

        String name="";
        boolean incorrectName =true;

        
        while (incorrectName){
            System.out.print("Entrez votre nom entre 3 et 20 caractères : ");
            try {
                name = scanner.nextLine(); // Read user input line
            }catch (NoSuchElementException e) {
                // If no line is available, inform and loop to retry.
                System.out.println("pas de ligne à lire");
            }

             if (name.equals("")){ 
                System.out.println("Il faut un nom !");
             }else if (name.length()<3) {
                System.out.println("Nom trop court (3 caractères minimum)");
             }else if (name.length()>20){
                System.out.println("Nom trop long (20 caractères maximum)");
             }else { //the name is considered correct we can get out of the loop
                incorrectName=false;
             }

        }

        System.out.println("Bonjour, " + name);


        return name;
    
    }
}