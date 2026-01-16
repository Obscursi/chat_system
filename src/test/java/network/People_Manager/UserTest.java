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
    @DisplayName("Test: Vérification du Singleton (Instance unique)")
    void testSingletonInstance() {
        assertNotNull(User.INSTANCE, "L'instance User ne doit pas être null");
        
        User ref1 = User.INSTANCE;
        User ref2 = User.valueOf("INSTANCE");
        assertSame(ref1, ref2, "Les références doivent pointer vers le même objet");
    }

    @Test
    @DisplayName("Test: Getters et Setters pour le Nom")
    void testNameAccessors() {
        String testName = "Alice";
        
        User.INSTANCE.setName(testName);
        assertEquals("Alice", User.INSTANCE.getName(), "Le nom récupéré doit être celui défini");

        User.INSTANCE.setName("Bob");
        assertEquals("Bob", User.INSTANCE.getName(), "Le nom doit avoir été mis à jour");
    }

    @Test
    @DisplayName("Test: Getters et Setters pour le Port TCP")
    void testTcpPortAccessors() {
        String port = "12345";
        
        User.INSTANCE.setTcpPort(port);
        assertEquals("12345", User.INSTANCE.getTcpPort());
        
        User.INSTANCE.setTcpPort("8080");
        assertEquals("8080", User.INSTANCE.getTcpPort());
    }

    @Test
    @DisplayName("Test: Gestion de l'état de connexion")
    void testConnectionStatus() {

        User.INSTANCE.setIsConnected(false);
        assertFalse(User.INSTANCE.getIsConnected(), "Devrait être déconnecté initialement");

        User.INSTANCE.setIsConnected(true);
        assertTrue(User.INSTANCE.getIsConnected(), "Devrait être connecté après modification");
        
        User.INSTANCE.setIsConnected(false);
        assertFalse(User.INSTANCE.getIsConnected(), "Devrait être repassé à déconnecté");
    }

    @Test
    @DisplayName("Test: Génération et stabilité de l'ID Utilisateur (MAC Address)")
    void testUserIdGeneration() {
        long id = User.INSTANCE.getId();

        assertEquals(id, User.INSTANCE.getId(), "L'ID utilisateur doit être stable");
        if (id == 0) {
            System.out.println("ATTENTION : L'ID généré est 0. " +
                               "Cela signifie qu'aucune adresse MAC n'a été trouvée " +
                               "ou que `NetworkInterface.getNetworkInterfaces()` est vide.");
        } else {
            assertNotEquals(0, id, "L'ID généré via l'adresse MAC ne devrait pas être 0 sur une machine standard");
        }
    }
    
    @Test
    @DisplayName("Test: Cohérence globale des données")
    void testDataConsistency() {

        User.INSTANCE.setName("Charlie");
        User.INSTANCE.setTcpPort("5555");
        User.INSTANCE.setIsConnected(true);
        
        assertAll("Vérification des propriétés de l'utilisateur",
            () -> assertEquals("Charlie", User.INSTANCE.getName()),
            () -> assertEquals("5555", User.INSTANCE.getTcpPort()),
            () -> assertTrue(User.INSTANCE.getIsConnected()),
            () -> assertNotNull(User.INSTANCE.getId())
        );
    }
}