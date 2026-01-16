package fr.insa.gei.application.GUI;

import java.time.LocalTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.swing.SwingUtilities;

import fr.insa.gei.application.Main;
import fr.insa.gei.application.People_Manager.User_Manager.ContactNotFound;
import fr.insa.gei.application.databases.DatabaseContactList;
import fr.insa.gei.application.databases.Databasesql;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Central registry for managing active chat windows.
 * <p>
 * This class tracks which conversation windows are currently open and routes
 * incoming network messages to the appropriate window. If a window is closed,
 * it redirects the message to storage and notification systems.
 * </p>
 */
public class WindowManager {

    private static final Logger LOGGER = LogManager.getLogger(WindowManager.class);

    /**
     * A thread-safe map linking Contact IDs to their open window instances.
     */
    private static final Map<String, updatableWindows> openWindows = new ConcurrentHashMap<>();

    /**
     * Registers a new window as active.
     * <p>
     * Must be called when a chat window is opened so the system knows
     * where to route future messages.
     * </p>
     *
     * @param window The window instance implementing the updatable interface.
     */
    public static void register(updatableWindows window) {
        openWindows.put(window.getWindowId(), window);
        LOGGER.info("Window register : " + window.getWindowId());
    }

    /**
     * Unregisters a window when it is closed.
     * <p>
     * Stops the system from trying to update a non-existent UI component.
     * </p>
     *
     * @param id The unique identifier of the window to remove.
     */
    public static void unregister(String id) {
        openWindows.remove(id);
        LOGGER.info("Window closed : " + id);
    }

    /**
     * Routes an incoming message to the correct destination.
     * <p>
     * If the target window is open, the message is displayed immediately.
     * If the window is closed, the message is saved to the database and a
     * notification is generated on the main dashboard.
     * </p>
     *
     * @param targetId The ID of the contact sending the message.
     * @param message  The content of the message.
     */
    public static void dispatchMessage(String targetId, String message) {
        updatableWindows window = openWindows.get(targetId);
        
        if (window != null) {
            // IMPORTANT : Les mises à jour Swing doivent se faire dans l'EDT
            SwingUtilities.invokeLater(() -> {
                window.updateData(message);
            });
        } else {
            LOGGER.warn("No window found for the id : " + targetId);
            LocalTime timestamp = LocalTime.now();
            Databasesql.insertChat(Long.parseLong(targetId), "other", message, timestamp);
            try {
                Main.app.addNotification("Message received from " + DatabaseContactList.getContact(Long.parseLong(targetId)).getName());
            } catch (ContactNotFound e) {
                LOGGER.error("Contact not found");
            }
            
        }
    }

    /**
     * Retrieves an active window instance by its ID.
     *
     * @param id The unique identifier of the window.
     * @return The window instance, or null if it is not currently open.
     */
    public static updatableWindows getWindow(String id) {
        return openWindows.get(id);
    }

    /**
     * Checks if a chat window for a specific contact is currently open.
     *
     * @param contactId The unique identifier of the contact.
     * @return {@code true} if the window is open; {@code false} otherwise.
     */
    public static boolean isOpen(Long contactId){
        return openWindows.containsKey(contactId.toString());
    }
}