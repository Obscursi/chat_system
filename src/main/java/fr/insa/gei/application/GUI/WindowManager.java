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

public class WindowManager {

    private static final Logger LOGGER = LogManager.getLogger(WindowManager.class);

    // Stocke la liaison ID -> Instance de fenêtre
    private static final Map<String, updatableWindows> openWindows = new ConcurrentHashMap<>();

    // Enregistrer une fenêtre à l'ouverture
    public static void register(updatableWindows window) {
        openWindows.put(window.getWindowId(), window);
        LOGGER.info("Window register : " + window.getWindowId());
    }

    // Retirer une fenêtre à la fermeture
    public static void unregister(String id) {
        openWindows.remove(id);
        LOGGER.info("Window closed : " + id);
    }

    // Méthode pour router le message vers la bonne fenêtre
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

    public static updatableWindows getWindow(String id) {
        return openWindows.get(id);
    }
    public static boolean isOpen(Long contactId){
        return openWindows.containsKey(contactId.toString());
    }
}