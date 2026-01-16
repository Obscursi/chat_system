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
    @DisplayName("Test of the constructor parsing")
    void testConstructorParsing() {
        LOGGER.info("Test : Parsing of constructor input string");

        String rawData = "UserUpdate:Alice:192.168.1.50:8080:12345";

        Contact contact = new Contact(rawData);


        assertEquals("Alice", contact.getName(), "The name must be Alice");
        assertEquals("192.168.1.50", contact.getIpAddress(), "The IP must match");
        assertEquals("8080", contact.getTcpPort(), "The port String must match");
        assertEquals(12345L, contact.getContactId(), "The ID must be parsed as Long");
        assertTrue(contact.getIsConnected(), "The contact must be connected by default");
    }

    @Test
    @DisplayName("Test conversion port (String -> Int)")
    void testGetTcpPortInt() {
        LOGGER.info("Test : Conversion Port String to Int");


        Contact contact = new Contact("Ignore:Bob:127.0.0.1:5555:999");
        

        contact.setTcpPort("4242");

        assertEquals(4242, contact.getTcpPortInt(), "The port must be converted to integer");
    }

    @Test
    @DisplayName("Test de conversion IP (String -> InetAddress)")
    void testGetInetAddress() {
        LOGGER.info("Test : Conversion IP String to InetAddress");

        Contact contact = new Contact("Ignore:Charlie:127.0.0.1:1234:100");

        InetAddress inet = contact.getInetAddress();
        assertNotNull(inet, "The InetAddress object must not be null");

        assertTrue(inet.getHostAddress().equals("127.0.0.1"), "The raw IP address must match");
    }

    @Test
    @DisplayName("Test basics Setters and Getters")
    void testSettersAndGetters() {
        LOGGER.info("Test : Changes of arguments with Setters");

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
    @DisplayName("Test Error handling for invalid IP address")
    void testInvalidIpAddress() {
        LOGGER.info("Test : Handling invalid IP address conversion");

        Contact contact = new Contact("Ignore:Hacker:AdresseInvalide:0:0");

        Exception exception = assertThrows(RuntimeException.class, () -> {
            contact.getInetAddress();
        });

        LOGGER.info("Exception catch like wanted : " + exception.getMessage());
        assertTrue(exception.getMessage().contains("Impossible to convert the IP"));
    }
}
