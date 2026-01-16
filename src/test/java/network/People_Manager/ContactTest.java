package network.People_Manager;

import java.net.InetAddress;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fr.insa.gei.application.People_Manager.User_Manager.Contact;

class ContactTest {

    private static final Logger LOGGER = LogManager.getLogger(ContactTest.class);

    @Test
    @DisplayName("Test du Constructeur avec format String")
    void testConstructorParsing() {
        LOGGER.info("Test : Parsing du constructeur Contact");

        String rawData = "UserUpdate:Alice:192.168.1.50:8080:12345";

        Contact contact = new Contact(rawData);


        assertEquals("Alice", contact.getName(), "Le nom doit être Alice");
        assertEquals("192.168.1.50", contact.getIpAddress(), "L'IP doit correspondre");
        assertEquals("8080", contact.getTcpPort(), "Le port String doit correspondre");
        assertEquals(12345L, contact.getContactId(), "L'ID doit être parsé en Long");
        assertTrue(contact.getIsConnected(), "Le contact doit être connecté par défaut");
    }

    @Test
    @DisplayName("Test de conversion du Port (String -> Int)")
    void testGetTcpPortInt() {
        LOGGER.info("Test : Conversion Port String vers Int");


        Contact contact = new Contact("Ignore:Bob:127.0.0.1:5555:999");
        

        contact.setTcpPort("4242");

        assertEquals(4242, contact.getTcpPortInt(), "Le port doit être converti en entier");
    }

    @Test
    @DisplayName("Test de conversion IP (String -> InetAddress)")
    void testGetInetAddress() {
        LOGGER.info("Test : Conversion IP String vers InetAddress");

        Contact contact = new Contact("Ignore:Charlie:127.0.0.1:1234:100");

        InetAddress inet = contact.getInetAddress();
        assertNotNull(inet, "L'objet InetAddress ne doit pas être null");

        assertTrue(inet.getHostAddress().equals("127.0.0.1"), "L'adresse IP brute doit correspondre");
    }

    @Test
    @DisplayName("Test Setters et Getters basiques")
    void testSettersAndGetters() {
        LOGGER.info("Test : Modification des attributs via Setters");

        Contact contact = new Contact("Ignore:Depart:0.0.0.0:0:0");

        contact.setName("Zoro");
        contact.setIpAddress("10.10.10.10");
        contact.setTcpPort("9090");
        contact.setContactId(777L);
        contact.setIsConnected(false);

        assertEquals("Zoro", contact.getName());
        assertEquals("10.10.10.10", contact.getIpAddress());
        assertEquals("9090", contact.getTcpPort());
        assertEquals(777L, contact.getContactId());
        assertFalse(contact.getIsConnected());
    }

    @Test
    @DisplayName("Test Gestion Erreur IP Invalide")
    void testInvalidIpAddress() {
        LOGGER.info("Test : Comportement sur IP invalide");

        Contact contact = new Contact("Ignore:Hacker:AdresseInvalide:0:0");

        Exception exception = assertThrows(RuntimeException.class, () -> {
            contact.getInetAddress();
        });

        LOGGER.info("Exception attrapée comme prévu : " + exception.getMessage());
        assertTrue(exception.getMessage().contains("Impossible de convertir l'IP"));
    }
}
