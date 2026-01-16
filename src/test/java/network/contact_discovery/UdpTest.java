package network.contact_discovery;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

import fr.insa.gei.application.network.Contact_Discovery.UdpSender;

class UdpTest {

    static String messageRecu =null;
    @Test
    void testEnvoiMessageSimple() throws Exception {
        String messageEnvoye = "Hello !";
        
        Thread serverThread = new Thread(() -> {
            try (DatagramSocket socket = new DatagramSocket(12345)) {
                byte[] buffer = new byte[1024];
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                
                
                socket.receive(packet);
                
                
                String msg = new String(packet.getData(), 0, packet.getLength(), StandardCharsets.UTF_8);
                messageRecu=msg;
                
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        
        serverThread.start(); // Démarrage de l'écoute

        Thread.sleep(100);

        UdpSender.sendMessage(messageEnvoye, "127.0.0.1");

        serverThread.join(1000);

        assertEquals("Hello !", messageRecu, "The received message should match the sent message.");
        System.out.println("");
    }
}