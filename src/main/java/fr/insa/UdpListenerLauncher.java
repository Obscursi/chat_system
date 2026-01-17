package fr.insa;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import fr.insa.gei.application.Gestion_r;
import fr.insa.gei.application.Main;
import fr.insa.gei.application.network.Contact_Discovery.UdpListener;
import fr.insa.gei.application.network.manager.TcpManager;
import fr.insa.gei.application.network.manager.ThreadManager;
import fr.insa.gei.application.network.messages.GenerateMessages;
import fr.insa.gei.application.network.messages.Message;

public class UdpListenerLauncher {
    
    private static final Logger LOGGER = LogManager.getLogger(Main.class);


    public static void launchUdpListener() {
        UdpListener serverThread = null;

        try {
            serverThread = new UdpListener(); // Start the listener thread to receive discovery messages.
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
            public void handle(String messageReceived, int numPort){ //on utilise pas l'@ IP pour l'instant
                LOGGER.info("Entry in the observer : ");

                Message receivedMessage = GenerateMessages.getMessageFromString(messageReceived);

                if (receivedMessage.getType().equals("tcpConnection")){ //if the message has this type we need to create a tcp server to receive the incoming connection
                    LOGGER.info("Entry in tcpConnection type message: ");
                    ThreadManager.startThread(() -> TcpManager.runServerTcp(numPort));//create a new thread to listen to the incoming tcp connection 
                }else{ //if it's not a tcpConnection then we just need to analyse the message (and eventually respond to it but in udp)
                    //Delegate message parsing and handling.
                    LOGGER.info("Entry in UDP type message: ");
                    Gestion_r message = new Gestion_r(messageReceived);
                    message.analyse();
                }
            }
        });
    }

    
}
