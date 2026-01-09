package fr.insa.gei.application.network.manager;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Scanner;

import fr.insa.gei.application.network.Contact_Discovery.Udp;
import fr.insa.gei.application.network.messages.GenerateMessages;



public class ThreadManager{

    public static void addDiscussionClientThread(InetAddress address, int port) {

        Runnable tcpDiscussion = () -> {
            System.out.println("Tentative de connexion au serveur...");

            // 1. On utilise "Socket" (TCP) et pas "DatagramSocket" (UDP)
            // Le try-with-resources (les parenthèses) ferme automatiquement le socket à la fin ou en cas d'erreur
            try (Socket socket = new Socket(address, port)) {
                
                System.out.println("Connecté au serveur !");

                // Pour envoyer du texte proprement en TCP
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                
                // IMPORTANT : Le Scanner doit être créé UNE SEULE FOIS, hors de la boucle
                Scanner scanner = new Scanner(System.in);


                System.out.print("Entrez votre message : ");
                String textWritten = scanner.nextLine(); //blocked here until user press enter
                
                out.println(textWritten); //send the message
                out.flush(); //security so that it sends the message (even "")

                System.out.println("Message envoyé : " + textWritten);
                System.out.println("Fermeture de la discussion.");

            } catch (IOException e) {
                System.err.println("Erreur dans le thread de discussion ");
            }
        };

        Thread thread = new Thread(tcpDiscussion);
        thread.start();
    }
    

    public static void addDiscussionServerThread(InetAddress address, int port){ //Exception vient de gen_message_for_tcp
        
        Runnable tcpDiscussion = () -> {
            System.out.println("\n\n\n");
            System.out.println("Envoie du message udp de connexion..");

            try {
                Udp.sendMessage(GenerateMessages.gen_message_for_tcp("tcpConnection",port),address.getHostAddress()); //peut throw une exception (à préciser)
            } catch (Exception e) {
                System.err.println("erreur lors de la génération du message udp pour l'initialisation de la connexion tcp");;
            }
            
            
                        // 1. ServerSocket : C'est l'objet qui "écoute" le réseau
            try (ServerSocket serverSocket = new ServerSocket(port)) {
                
                System.out.println("[Serveur] En attente d'un client...");

                // 2. accept() : C'est BLOQUANT. Le thread s'arrête ici jusqu'à ce qu'un client se connecte.
                // Une fois connecté, il renvoie un socket dédié à ce client précis.
                Socket socketClient = serverSocket.accept();
                
                System.out.println("[Serveur] Client connecté : " + socketClient.getInetAddress());

                // 3. Préparation pour LIRE (InputStream)
                BufferedReader in = new BufferedReader(new InputStreamReader(socketClient.getInputStream()));

                String messageRecu;

                // 4. Boucle de lecture
                // in.readLine() bloque jusqu'à recevoir une ligne (\n)
                // Il renvoie null si le client se déconnecte proprement
                while ((messageRecu = in.readLine()) != null) {
                    System.out.println("[Serveur] Message reçu : " + messageRecu);
                }

                System.out.println("[Serveur] Le client s'est déconnecté.");
                // Le try-with-resources fermera le ServerSocket à la fin du bloc

            } catch (IOException e) {
                System.err.println("[Serveur] Erreur ");
            }
        };

        // 2. Création et démarrage du Thread
        Thread thread = new Thread(tcpDiscussion);
        thread.start();
    }

} 

