package network.message;

import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.fail;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fr.insa.gei.application.People_Manager.User_Manager.User;
import fr.insa.gei.application.network.messages.GenerateMessages;
import fr.insa.gei.application.network.messages.Message;

class GenerateMessagesTest {

    private static final String TEST_USER_NAME = "TestUnitUser";
    private static final String TEST_USER_PORT = "1234";

    /**
     * Configuration du Singleton User avant les tests.
     * GenerateMessages utilise User.INSTANCE pour construire ses chaînes.
     */
    @BeforeAll
    static void setUpUserEnv() {
        User.INSTANCE.setName(TEST_USER_NAME);
        User.INSTANCE.setTcpPort(TEST_USER_PORT);
        // L'ID est généré automatiquement par le User via l'adresse MAC.
        // On ne peut pas le setter manuellement, mais on le lira pour vérification.
    }

    @Test
    @DisplayName("Test: Conversion String vers Message (getMessageFromString)")
    void testGetMessageFromString() {
        // La méthode getMessageFromString s'attend à ce format (basé sur les indices du code source) :
        // tab[0]=Type : tab[1]=Name : tab[2]=IP : tab[3]=Port : tab[4]=ID : tab[5]=H : tab[6]=M : tab[7]=S
        
        long expectedId = 999888L;
        String rawMessage = "HELLO:Bob:192.168.1.15:5000:" + expectedId + ":14:30:05";

        Message msg = GenerateMessages.getMessageFromString(rawMessage);

        assertNotNull(msg, "L'objet Message créé ne doit pas être null");

        // Vérification avec les getters de votre classe Message.java
        assertEquals("HELLO", msg.getType());
        assertEquals(expectedId, msg.getAuthorId()); // C'est bien getAuthorId() dans votre classe
        
        // Vérification de l'heure
        LocalTime time = msg.getTimestamp();
        assertEquals(14, time.getHour());
        assertEquals(30, time.getMinute());
        assertEquals(5, time.getSecond());
    }

    @Test
    @DisplayName("Test: Génération message UDP (Nécessite Internet)")
    void testGenMessageUdp() {
        try {
            String msgType = "Discovery";
            
            // Appel de la méthode qui se connecte au socket
            String result = GenerateMessages.gen_message_udp(msgType);
            
            assertNotNull(result);
            
            // Découpage pour vérification
            String[] parts = result.split(":");
            
            // Format attendu : Type:Name:IP:Port:ID:H:M:S (8 éléments)
            assertEquals(8, parts.length, "Le message généré doit avoir 8 segments");
            
            // 1. Vérif Type
            assertEquals(msgType, parts[0]);
            
            // 2. Vérif Nom (Issu du Singleton User)
            assertEquals(TEST_USER_NAME, parts[1]);
            
            // 3. Vérif IP (Ne doit pas être vide)
            assertFalse(parts[2].isEmpty());
            // Vérifie l'effet de bord sur la variable statique 'address'
            assertEquals(parts[2], GenerateMessages.address);
            
            // 4. Vérif Port (Issu du Singleton User)
            assertEquals(TEST_USER_PORT, parts[3]);
            
            // 5. Vérif ID (Issu du Singleton User)
            assertEquals(String.valueOf(User.INSTANCE.getId()), parts[4]);
            
        } catch (Exception e) {
            fail("Le test UDP a échoué (Vérifiez votre connexion internet) : " + e.getMessage());
        }
    }

    @Test
    @DisplayName("Test: Génération message TCP avec port spécifique")
    void testGenMessageForTcp() {
        try {
            String msgType = "Chat";
            int specificTcpPort = 7777; // Un port différent de celui du User (1234)

            String result = GenerateMessages.gen_message_for_tcp(msgType, specificTcpPort);
            
            String[] parts = result.split(":");
            
            // Point clé : le port dans le message (index 3) doit être 7777, pas 1234
            assertEquals(String.valueOf(specificTcpPort), parts[3], 
                "Le port dans le message TCP doit correspondre à l'argument fourni");
            
            // Les autres champs doivent rester cohérents
            assertEquals(msgType, parts[0]);
            assertEquals(TEST_USER_NAME, parts[1]);
            assertEquals(String.valueOf(User.INSTANCE.getId()), parts[4]);

        } catch (Exception e) {
            fail("Le test TCP a échoué : " + e.getMessage());
        }
    }
}