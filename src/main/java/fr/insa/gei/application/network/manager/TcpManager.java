package fr.insa.gei.application.network.manager;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

import fr.insa.gei.application.GUI.WindowManager;
import fr.insa.gei.application.People_Manager.User_Manager.ContactNotFound;
import fr.insa.gei.application.People_Manager.User_Manager.User;
import fr.insa.gei.application.databases.DatabaseContactList;
import fr.insa.gei.application.network.Contact_Discovery.Udp;
import fr.insa.gei.application.network.messages.GenerateMessages;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class TcpManager {

    private static final Logger LOGGER = LogManager.getLogger(TcpManager.class);


    public static void runServerTcp(int port){
        // 1. ServerSocket : C'est l'objet qui "écoute" le réseau
            try (ServerSocket serverSocket = new ServerSocket(port)) {
                
                LOGGER.info("[Serveur] En attente d'un client...");

                // 2. accept() : C'est BLOQUANT. Le thread s'arrête ici jusqu'à ce qu'un client se connecte.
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
                }catch (Exception r){
                    LOGGER.error("[Serveur TCP] Erreur. Error code : {}", r.getMessage());
                }
                

            } catch (Exception r) {
                LOGGER.error("[Serveur TCP] Erreur. Error code : {}", r.getMessage());
            }
    }

    public static void runClientTcp(String address, int port, String Message){
        System.out.println("Envoie du message udp de connexion..");

            try { 
                String message = GenerateMessages.gen_message_for_tcp("tcpConnection", port);
                Udp.sendMessage(message, address); //Envoi de la demande de connexion (UDP)

                Thread.sleep(500);//on laissee le temps au server d'écouter

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.err.println("L'attente de connexion a été interrompue.");
                return;
            } catch (Exception e) {
                System.err.println("Erreur lors de l'initialisation UDP : " + e.getMessage());
            }

            // Le try-with-resources (les parenthèses) ferme automatiquement le socket à la fin ou en cas d'erreur
            try (Socket socket = new Socket(address, port)) {
                
                System.out.println("Connecté au serveur !");

                
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true); //to send text properly in TCP
                    
                out.println(Message); //send the message
                out.flush(); //security so that it sends the message (even "")
                System.out.println("Message envoyé : " + Message);


            } catch (IOException e) {
                System.out.println(e);
                System.err.println("Erreur dans le thread de discussion client ");
            }
    }
    
}
