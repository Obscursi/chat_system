package fr.insa.gei.application;

import java.io.IOException;
import java.net.InetAddress;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import fr.insa.gei.application.GUI.MainFrame;
import fr.insa.gei.application.People_Manager.User_Manager.User;
import fr.insa.gei.application.network.Contact_Discovery.UdpListener;
import fr.insa.gei.application.network.manager.TcpManager;
import fr.insa.gei.application.network.manager.ThreadManager;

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
            app = new MainFrame(User.INSTANCE);
            app.setVisible(true);
        });
        
        UdpListener serverThread = null;

        try {
            serverThread = new UdpListener();
            // Start the listener thread to receive discovery messages.
            serverThread.start();
        }catch (RuntimeException error){
            LOGGER.error("Error, UDP port not open");
            Main.app.showError("UDP Socket Listener Error","Udp port 12345 failed to open");
            //sleep(5000);
            Main.app.quit();
        }catch (Exception e) {
            LOGGER.error("Error in the UDP Listener"); //voir s'il n'y pas d'autres erreurs fatales
        }

        serverThread.addObserver(new UdpListener.Observer() {
            @Override
            public void handle(InetAddress address, int numPort){ //on utilise pas l'@ IP pour l'instant
                LOGGER.info("Entry in the observer : ");
                ThreadManager.startThread(() -> TcpManager.runServerTcp(numPort));//créer un nouveau thread avec l'aide de ThreadManager
                //ce nouveau thread envoie un msg sur le port spécifié et l'adresse IP
                //ils peuvent discutter trql, chacun a l'@ IP et le port de l'autre
            }
        });
        
        

    }
}
