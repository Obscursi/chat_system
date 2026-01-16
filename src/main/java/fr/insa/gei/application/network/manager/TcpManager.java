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
                
                serverSocket.setSoTimeout(SERVER_TIMEOUT_MS);

                LOGGER.info("[Server] Waiting for a client");

                try (Socket socketClient = serverSocket.accept()) {
                    LOGGER.info("[Server] Client connected : {}", socketClient.getInetAddress());

                    BufferedReader in= new BufferedReader(new InputStreamReader(socketClient.getInputStream()));

                    String messageRecu=in.readLine();

                    if (messageRecu != null) {
                        LOGGER.info("[Server] Message received : {}", messageRecu);
                        
                        try {
                            Long contactId = DatabaseContactList.getIdViaIp(socketClient.getInetAddress());
                            WindowManager.dispatchMessage(contactId.toString(), messageRecu);
                        }catch (ContactNotFound e){
                            LOGGER.error("No contact found with this ip address. Error code : {}", e.getMessage());
                        }
                    }else {
                        LOGGER.info("The client disconnected without sending a message");
                    }

                    LOGGER.info("[Server] The client has disconnected.");

                }catch (SocketTimeoutException e) {
                    LOGGER.info("[Server TCP] Timeout : No one connected after 5 sec.");
                }catch (IOException r){
                    LOGGER.error("[Server TCP] Error. Error code : {}", r.getMessage());
                }
                

            } catch (IOException r) {
                LOGGER.error("[Serveur TCP] Error. Error code : {}", r.getMessage());
            }
    }

    public static void runClientTcp(String addressIp, String messageToSend){
        LOGGER.info("Sending Udp connection message");
            int randomPort = ThreadLocalRandom.current().nextInt(1024, 65001);

            try { 

                String message = GenerateMessages.gen_message_for_tcp("tcpConnection", randomPort);
                UdpSender.sendMessage(message, addressIp);

                Thread.sleep(CLIENT_CONNECTION_DELAY_MS);

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                LOGGER.error("The waiting of connectiong has been interrupt. Error code : {}", e.getMessage());
                return;
            } catch (Exception e) {
                LOGGER.error("Error while initializing UDP : " + e.getMessage());
            }

            try (Socket socket = new Socket(addressIp, randomPort)) {
                
                LOGGER.info("Connected to the Server !");

                
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                    
                out.println(messageToSend);
                out.flush();
                LOGGER.info("Message send : " + messageToSend);


            } catch (IOException e) {
                LOGGER.error("Error in the chat client Thread. Error code : {}", e.getMessage());
            }
    }
    
}
