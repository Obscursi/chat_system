package fr.insa.gei.application.network.manager;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.util.concurrent.ThreadLocalRandom;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import fr.insa.gei.application.GUI.WindowManager;
import fr.insa.gei.application.People_Manager.User_Manager.ContactNotFound;
import fr.insa.gei.application.databases.DatabaseContactList;
import fr.insa.gei.application.network.Contact_Discovery.UdpSender;
import fr.insa.gei.application.network.messages.GenerateMessages;

public class TcpManager {

    private static final Logger LOGGER = LogManager.getLogger(TcpManager.class);
    private static final int SERVER_TIMEOUT_MS = 5000;
    private static final int CLIENT_CONNECTION_DELAY_MS = 500;

    public static void runServerTcp(int port){
            try (ServerSocket serverSocket = new ServerSocket(port)) {
                
                serverSocket.setSoTimeout(SERVER_TIMEOUT_MS); // throw SocketTimeoutException after 10s if the Client is still not connected

                LOGGER.info("[Serveur] En attente d'un client...");

                // accept() : C'est BLOQUANT. Le thread s'arrête ici jusqu'à ce qu'un client se connecte.
                // Une fois connecté, il renvoie un socket dédié à ce client précis.
                try (Socket socketClient = serverSocket.accept()) {
                    LOGGER.info("[Serveur] Client connecté : {}", socketClient.getInetAddress());

                    // 3. Préparation pour LIRE (InputStream)
                    BufferedReader in= new BufferedReader(new InputStreamReader(socketClient.getInputStream()));

                    String messageRecu=in.readLine(); // in.readLine() bloque jusqu'à recevoir une ligne (\n)

                    if (messageRecu != null) {
                        LOGGER.info("[Serveur] Message reçu : {}", messageRecu);
                        
                        try {
                            Long contactId = DatabaseContactList.getIdViaIp(socketClient.getInetAddress());
                            WindowManager.dispatchMessage(contactId.toString(), messageRecu);
                        }catch (ContactNotFound e){
                            LOGGER.error("Aucun contact avec cette adresse IP n'a été trouvé. Error code : {}", e.getMessage());
                        }
                    }else {
                        LOGGER.info("Le client s'est déconnecté sans envoyer de message");
                    }

                    LOGGER.info("[Serveur] Le client s'est déconnecté.");
                    // Le try-with-resources fermera le ServerSocket à la fin du bloc
                }catch (SocketTimeoutException e) {
                    LOGGER.info("[Serveur TCP] Timeout : Personne ne s'est connecté après 5s.");
                }catch (IOException r){
                    LOGGER.error("[Serveur TCP] Erreur. Error code : {}", r.getMessage());
                }
                

            } catch (IOException r) {
                LOGGER.error("[Serveur TCP] Erreur. Error code : {}", r.getMessage());
            }
    }

    public static void runClientTcp(String addressIp, String messageToSend){
        LOGGER.info("Envoie du message udp de connexion..");
            int randomPort = ThreadLocalRandom.current().nextInt(1024, 65001);

            try { 

                String message = GenerateMessages.gen_message_for_tcp("tcpConnection", randomPort);
                UdpSender.sendMessage(message, addressIp); //Envoi de la demande de connexion (UDP)

                Thread.sleep(CLIENT_CONNECTION_DELAY_MS);//we let the time for the server to be ready for the tcp connection

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                LOGGER.error("L'attente de connexion a été interrompue. Error code : {}", e.getMessage());
                return;
            } catch (Exception e) {
                LOGGER.error("Erreur lors de l'initialisation UDP : " + e.getMessage());
            }

            try (Socket socket = new Socket(addressIp, randomPort)) {
                
                LOGGER.info("Connecté au serveur !");

                
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true); //to send text properly in TCP
                    
                out.println(messageToSend); //send the message
                out.flush(); //security so that it sends the message (even "")
                LOGGER.info("Message envoyé : " + messageToSend);


            } catch (IOException e) {
                LOGGER.error("Erreur dans le thread de discussion client. Error code : {}", e.getMessage());
            }
    }
    
}
