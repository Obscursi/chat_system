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

    @BeforeAll
    static void setUpUserEnv() {
        User.INSTANCE.setName(TEST_USER_NAME);
        User.INSTANCE.setTcpPort(TEST_USER_PORT);
    }

    @Test
    @DisplayName("Test: Conversion String to Message (getMessageFromString)")
    void testGetMessageFromString() {
        
        long expectedId = 999888L;
        String rawMessage = "HELLO:Bob:192.168.1.15:5000:" + expectedId + ":14:30:05";

        Message msg = GenerateMessages.getMessageFromString(rawMessage);

        assertNotNull(msg, "The Message object created should not be null");
        assertEquals("HELLO", msg.getType());
        assertEquals(expectedId, msg.getAuthorId());

        LocalTime time = msg.getTimestamp();
        assertEquals(14, time.getHour());
        assertEquals(30, time.getMinute());
        assertEquals(5, time.getSecond());
    }

    @Test
    @DisplayName("Test: Generate message UDP (Needs internet connection)")
    void testGenMessageUdp() {
        try {
            String msgType = "Discovery";

            String result = GenerateMessages.gen_message_udp(msgType);
            
            assertNotNull(result);
            
            String[] parts = result.split(":");

            assertEquals(8, parts.length, "The generated message must have 8 segments");
            

            assertEquals(msgType, parts[0]);
            
            assertEquals(TEST_USER_NAME, parts[1]);
            
            assertFalse(parts[2].isEmpty());
            assertEquals(parts[2], GenerateMessages.address);
            
            assertEquals(TEST_USER_PORT, parts[3]);
            
            assertEquals(String.valueOf(User.INSTANCE.getId()), parts[4]);
            
        } catch (Exception e) {
            fail("The UDP test failed (Check your internet connection): " + e.getMessage());
        }
    }

    @Test
    @DisplayName("Test: Generate message TCP with specific port")
    void testGenMessageForTcp() {
        try {
            String msgType = "Chat";
            int specificTcpPort = 7777;

            String result = GenerateMessages.gen_message_for_tcp(msgType, specificTcpPort);
            
            String[] parts = result.split(":");

            assertEquals(String.valueOf(specificTcpPort), parts[3], 
                "The port in the TCP message must correspond to the provided argument");
            
            assertEquals(msgType, parts[0]);
            assertEquals(TEST_USER_NAME, parts[1]);
            assertEquals(String.valueOf(User.INSTANCE.getId()), parts[4]);

        } catch (Exception e) {
            fail("The TCP test failed: " + e.getMessage());
        }
    }
}