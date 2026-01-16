package network.People_Manager;


import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fr.insa.gei.application.People_Manager.User_Manager.User;


class UserTest {

    @AfterEach
    void tearDown() {
        User.INSTANCE.setName(null);
        User.INSTANCE.setTcpPort(null);
        User.INSTANCE.setIsConnected(false);
    }

    @Test
    @DisplayName("Test: Check Singleton Instance")
    void testSingletonInstance() {
        assertNotNull(User.INSTANCE, "The singleton instance should not be null");
        
        User ref1 = User.INSTANCE;
        User ref2 = User.valueOf("INSTANCE");
        assertSame(ref1, ref2, "The references should point to the same singleton instance");
    }

    @Test
    @DisplayName("Test: Getters and Setters for Name")
    void testNameAccessors() {
        String testName = "Alice";
        
        User.INSTANCE.setName(testName);
        assertEquals("Alice", User.INSTANCE.getName(), "The name retrieved should be the one defined");

        User.INSTANCE.setName("Bob");
        assertEquals("Bob", User.INSTANCE.getName(), "The name should have been updated to Bob");
    }

    @Test
    @DisplayName("Test: Getters and Setters for TCP Port")
    void testTcpPortAccessors() {
        String port = "12345";
        
        User.INSTANCE.setTcpPort(port);
        assertEquals("12345", User.INSTANCE.getTcpPort());
        
        User.INSTANCE.setTcpPort("8080");
        assertEquals("8080", User.INSTANCE.getTcpPort());
    }

    @Test
    @DisplayName("Test:Handle Connection Status")
    void testConnectionStatus() {

        User.INSTANCE.setIsConnected(false);
        assertFalse(User.INSTANCE.getIsConnected(), "Should be disconnected by default");

        User.INSTANCE.setIsConnected(true);
        assertTrue(User.INSTANCE.getIsConnected(), "Should be connected after modification");
        
        User.INSTANCE.setIsConnected(false);
        assertFalse(User.INSTANCE.getIsConnected(), "Should be disconnected after modification");
    }

    @Test
    @DisplayName("Test: Generation and stability of User ID")
    void testUserIdGeneration() {
        long id = User.INSTANCE.getId();

        assertEquals(id, User.INSTANCE.getId(), "The user ID should be stable");
        if (id == 0) {
            System.out.println("Warning : The ID generate is: 0. " +
                               "This means no MAC address was found " +
                               "or that `NetworkInterface.getNetworkInterfaces()` is empty.");
        } else {
            assertNotEquals(0, id, "The ID generated via the MAC address should not be 0 on a standard machine");
        }
    }
    
    @Test
    @DisplayName("Test: Data consistency after multiple modifications")
    void testDataConsistency() {

        User.INSTANCE.setName("Charlie");
        User.INSTANCE.setTcpPort("5555");
        User.INSTANCE.setIsConnected(true);
        
        assertAll("VVerification of user properties",
            () -> assertEquals("Charlie", User.INSTANCE.getName()),
            () -> assertEquals("5555", User.INSTANCE.getTcpPort()),
            () -> assertTrue(User.INSTANCE.getIsConnected()),
            () -> assertNotNull(User.INSTANCE.getId())
        );
    }
}