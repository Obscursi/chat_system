package fr.insa.gei.application;

import static fr.insa.gei.application.UdpListenerLauncher.launchUdpListener;

import java.io.IOException;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import fr.insa.gei.application.GUI.MainFrame;
import fr.insa.gei.application.People_Manager.User_Manager.User;

public class Main {

    public static MainFrame app;

    /**
     * Application main method.
     *
     * <p>Creates the local user, starts the UDP listener thread and broadcasts
     * a Connect message. It also prompts for the local user name and rebroadcasts
     * Connect after the name is set.</p>
     *
     * @param args command line arguments (unused)
     * @throws IOException if an IO error occurs during startup (not typically propagated)
     */

    private static final Logger LOGGER = LogManager.getLogger(Main.class);

    public static void main(String[] args) throws IOException {

        

        javax.swing.SwingUtilities.invokeLater(() -> {
            app = new MainFrame();
            app.setVisible(true);
        });

        try {
            User.INSTANCE.init();
        } catch (Exception e) {
            LOGGER.fatal("Failed to initialize local user: {}", e.getMessage());
            app.showError("Fatal Error", "Could not initialize local user. The application will exit.");
            return; // Exit application if user initialization fails
        }
        
        launchUdpListener();

        LOGGER.info("Application started successfully.");

    }
}
