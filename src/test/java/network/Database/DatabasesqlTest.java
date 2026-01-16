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
        LOGGER.info("--- Beginning of the test : Creation of the environment ---");
        try {
            dropTestTable();
        } catch (SQLException e) {
            LOGGER.error("Erreur during cleaning : {}", e.getMessage());
        }
    }

    @AfterEach
    void tearDown() {
        try {
            dropTestTable();
            LOGGER.info("Cleaning after test successful.");
        } catch (SQLException e) {
            LOGGER.error("Error during cleaning : {}", e.getMessage());
        }
        LOGGER.info("--- end ---\n");
    }

    private void dropTestTable() throws SQLException {
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement()) {
            stmt.execute("DROP TABLE IF EXISTS Chat_" + TEST_ID);
        }
    }

    @Test
    void testCreateChatTable() {
        LOGGER.info("Test : Creation of the chat table");
        
        Databasesql.createChatTable(TEST_ID);

        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            DatabaseMetaData meta = conn.getMetaData();
            try (ResultSet res = meta.getTables(null, null, "chat_" + TEST_ID, null)) {
                
                boolean tableExists = res.next();
                assertTrue(tableExists, "The table chat_" + TEST_ID + " should exist.");
                
                LOGGER.info("Successful creation of the table chat_{}", TEST_ID);
            }
        } catch (SQLException e) {
            LOGGER.error("Error during table creation : {}", e.getMessage());
            fail("Error SQL : " + e.getMessage());
        }
    }

    @Test
    void testInsertAndSelectChat() throws SQLException {
        LOGGER.info("Test : Isertion and selection of messages in the Chat table");

        String sender = "user_test_log4j";
        String content = "Test with Log4J";
        LocalTime now = LocalTime.now().withNano(0);

        Databasesql.createChatTable(TEST_ID);

        LOGGER.debug("Insertion du message : '{}' à {}", content, now);
        Databasesql.insertChat(TEST_ID, sender, content, now);

        ResultSet rs = Databasesql.selectChat(TEST_ID);
        assertNotNull(rs, "The result set should not be null.");

        if (rs.next()) {
            LOGGER.info("Données récupérées avec succès.");
            assertEquals(TEST_ID, rs.getLong("id_contact"));
            assertEquals(sender, rs.getString("sender"));
            assertEquals(content, rs.getString("content"));
            assertEquals(now.toString(), rs.getString("timestamp"));
        } else {
            LOGGER.error("No data found after insertion !");
            fail("The ResultSet is empty.");
        }

        Statement stmt = rs.getStatement();
        Connection conn = stmt.getConnection();
        rs.close();
        stmt.close();
        conn.close();
    }

    @Test
    void testDeleteChat() throws SQLException {
        LOGGER.info("Test : Deletion of a message from the Chat table");

        LocalTime timeToDelete = LocalTime.of(10, 0, 0);
        LocalTime timeToKeep = LocalTime.of(11, 0, 0);

        Databasesql.createChatTable(TEST_ID);

        Databasesql.insertChat(TEST_ID, "user", "to delete", timeToDelete);
        Databasesql.insertChat(TEST_ID, "user", "to keep", timeToKeep);

        LOGGER.info("Deletion of the message at {}", timeToDelete);
        Databasesql.deleteChat(TEST_ID.toString(), timeToDelete);

        ResultSet rs = Databasesql.selectChat(TEST_ID);
        
        int count = 0;
        while (rs.next()) {
            count++;
            LOGGER.debug("Message keep at : {} - {}", rs.getString("content"), rs.getString("timestamp"));
            assertEquals(timeToKeep.toString(), rs.getString("timestamp"));
        }

        assertEquals(1, count, "Only one message should remain.");
        
        rs.getStatement().getConnection().close();
    }
}
