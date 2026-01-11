package network;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

import fr.insa.gei.application.network.Contact_Discovery.Udp;

class UdpTest {

    static String messageRecu =null; //so that it can be used in 2 different threads
    @Test
    void testEnvoiMessageSimple() throws Exception {
        String messageEnvoye = "Salut !";
        

        // 1. On lance un petit serveur "écouteur" dans un Thread à part
        Thread serverThread = new Thread(() -> {
            try (DatagramSocket socket = new DatagramSocket(12345)) {
                byte[] buffer = new byte[1024];
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                
                // Il attend ici (bloquant)
                socket.receive(packet);
                
                // On récupère le texte et on le met dans la boîte
                String msg = new String(packet.getData(), 0, packet.getLength(), StandardCharsets.UTF_8);
                messageRecu=msg;
                
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        
        serverThread.start(); // Démarrage de l'écoute

        Thread.sleep(100); // Petite pause indispensable pour laisser le temps au serveur de s'ouvrir

        Udp.sendMessage(messageEnvoye, "127.0.0.1");

        // 3. On attend que le serveur ait fini de travailler (max 1 seconde)
        serverThread.join(1000);

        assertEquals("Salut !", messageRecu, "Le message reçu doit être identique à l'envoi");
    }
}