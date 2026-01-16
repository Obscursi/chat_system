package network.Database;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalTime;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import fr.insa.gei.application.databases.Databasesql;

class DatabasesqlTest {

    private static final Logger LOGGER = LogManager.getLogger(DatabasesqlTest.class);
    
    private static final Long TEST_ID = 99999L;
    private static final String DB_URL = "jdbc:sqlite:database.db";

    @BeforeEach
    void setUp() {
        LOGGER.info("--- Début d'un test : Préparation de l'environnement ---");
        try {
            dropTestTable();
        } catch (SQLException e) {
            LOGGER.error("Erreur lors du nettoyage pré-test : {}", e.getMessage());
        }
    }

    @AfterEach
    void tearDown() {
        try {
            dropTestTable();
            LOGGER.info("Nettoyage post-test effectué.");
        } catch (SQLException e) {
            LOGGER.error("Erreur lors du nettoyage post-test : {}", e.getMessage());
        }
        LOGGER.info("--- Fin du test ---\n");
    }

    private void dropTestTable() throws SQLException {
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement()) {
            stmt.execute("DROP TABLE IF EXISTS discussion_" + TEST_ID);
        }
    }

    @Test
    void testCreateDiscussionTable() {
        LOGGER.info("Test : Création de la table de discussion");
        
        Databasesql.createDiscussionTable(TEST_ID);

        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            DatabaseMetaData meta = conn.getMetaData();
            try (ResultSet res = meta.getTables(null, null, "discussion_" + TEST_ID, null)) {
                
                boolean tableExists = res.next();
                assertTrue(tableExists, "La table discussion_" + TEST_ID + " devrait exister.");
                
                LOGGER.info("Succès : La table a bien été trouvée dans la BDD.");
            }
        } catch (SQLException e) {
            LOGGER.error("Echec du test de création : Exception SQL levée", e);
            fail("Erreur SQL : " + e.getMessage());
        }
    }

    @Test
    void testInsertAndSelectDiscussion() throws SQLException {
        LOGGER.info("Test : Insertion et Lecture de messages");

        String expediteur = "user_test_log4j";
        String contenu = "Message de test avec Log4J";
        LocalTime now = LocalTime.now().withNano(0);

        Databasesql.createDiscussionTable(TEST_ID);

        LOGGER.debug("Insertion du message : '{}' à {}", contenu, now);
        Databasesql.insertDiscussion(TEST_ID, expediteur, contenu, now);

        ResultSet rs = Databasesql.selectDiscussion(TEST_ID);
        assertNotNull(rs, "Le ResultSet ne doit pas être null");

        if (rs.next()) {
            LOGGER.info("Données récupérées avec succès.");
            assertEquals(TEST_ID, rs.getLong("id_contact"));
            assertEquals(expediteur, rs.getString("expediteur"));
            assertEquals(contenu, rs.getString("contenu"));
            assertEquals(now.toString(), rs.getString("date_envoi"));
        } else {
            LOGGER.error("Aucune donnée trouvée après insertion !");
            fail("Le ResultSet est vide.");
        }

        Statement stmt = rs.getStatement();
        Connection conn = stmt.getConnection();
        rs.close();
        stmt.close();
        conn.close();
    }

    @Test
    void testDeleteDiscussion() throws SQLException {
        LOGGER.info("Test : Suppression de messages spécifique");

        LocalTime timeToDelete = LocalTime.of(10, 0, 0);
        LocalTime timeToKeep = LocalTime.of(11, 0, 0);

        Databasesql.createDiscussionTable(TEST_ID);

        Databasesql.insertDiscussion(TEST_ID, "user", "A supprimer", timeToDelete);
        Databasesql.insertDiscussion(TEST_ID, "user", "A garder", timeToKeep);

        LOGGER.info("Suppression du message de {}", timeToDelete);
        Databasesql.deleteDiscussion(TEST_ID.toString(), timeToDelete);

        ResultSet rs = Databasesql.selectDiscussion(TEST_ID);
        
        int count = 0;
        while (rs.next()) {
            count++;
            LOGGER.debug("Message restant en base : {} - {}", rs.getString("contenu"), rs.getString("date_envoi"));
            assertEquals(timeToKeep.toString(), rs.getString("date_envoi"));
        }

        assertEquals(1, count, "Il ne devrait rester qu'un seul message.");
        
        rs.getStatement().getConnection().close();
    }
}
