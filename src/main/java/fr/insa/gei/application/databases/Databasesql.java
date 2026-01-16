package fr.insa.gei.application.databases;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalTime;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Handles persistent storage of chat history using a SQLite database.
 * <p>
 * This class manages the creation of tables for each conversation and provides
 * methods to insert, retrieve, and delete messages associated with specific contacts.
 * </p>
 */
public class Databasesql {

   private static final Logger LOGGER = LogManager.getLogger(Databasesql.class);

   /**
    * Initializes a dedicated storage table for a specific contact's conversation.
    * <p>
    * If the table already exists, no action is taken. This ensures that a structure
    * is ready to store messages before any exchange begins.
    * </p>
    *
    * @param contactID The unique identifier of the contact, used to name the specific table.
    */
   public static void createChatTable(Long contactID) {
      Connection c = null;
      Statement stmt = null;
      
      try {
         Class.forName("org.sqlite.JDBC");
         c = DriverManager.getConnection("jdbc:sqlite:database.db");
         LOGGER.info("Opened database successfully");

         stmt = c.createStatement();
         String sql = "CREATE TABLE IF NOT EXISTS chat_" + contactID + " (" + 
             "id_contact INTEGER NOT NULL, " + // ID manuel (Ordre corrigé)
             "sender VARCHAR(50) NOT NULL, " +
             "content TEXT NOT NULL, " +
             "timestamp TIMESTAMP PRIMARY KEY NOT NULL" + // Date manuelle (Plus de Default, plus de PK)
             ");";
         stmt.executeUpdate(sql);
         stmt.close();
         c.close();
      } catch ( Exception e ) {
         LOGGER.error( e.getClass().getName() + ": " + e.getMessage() );
      }
      LOGGER.info("Table created successfully");
   }

   /**
    * Persists a new message into the database history.
    * <p>
    * This method saves the sender, the content, and the precise time of the message
    * into the table dedicated to the specified contact.
    * </p>
    *
    * @param ID         The unique identifier of the contact (conversation owner).
    * @param expediteur The name of the person who sent the message.
    * @param Message    The actual text content of the message.
    * @param timestamp  The time at which the message was sent or received.
    */
   public static void insertChat(Long ID, String expediteur, String Message, LocalTime timestamp) {
      Connection c = null;
      PreparedStatement pstmt = null; 
   
      try {
         Class.forName("org.sqlite.JDBC");
         c = DriverManager.getConnection("jdbc:sqlite:database.db");
         c.setAutoCommit(false);
         LOGGER.info("Opened database successfully");

         String sql = "INSERT INTO chat_" + ID +  " (id_contact, sender, content, timestamp) " +
                     "VALUES (?, ?, ?, ?)"; 

         pstmt = c.prepareStatement(sql);
         
         pstmt.setLong(1, ID);
         pstmt.setString(2, expediteur);
         pstmt.setString(3, Message);
         pstmt.setString(4, timestamp.toString());

         pstmt.executeUpdate();

         pstmt.close();
         c.commit();
         c.close();
      } catch ( Exception e ) {
         LOGGER.error( e.getClass().getName() + ": " + e.getMessage() );
         e.printStackTrace(); 
      }
      LOGGER.info("Records created successfully");
   }


   /**
    * Retrieves the entire conversation history for a specific contact.
    * <p>
    * This allows the application to reload and display past messages when
    * opening a chat window.
    * </p>
    *
    * @param id_contact The unique identifier of the contact whose history is requested.
    * @return A {@link ResultSet} containing all messages exchanged with this contact, 
    * or null if an error occurs.
    */
   public static ResultSet selectChat(Long id_contact) {

   Connection c = null;
   Statement stmt = null;
   ResultSet rs = null;
   try {
      Class.forName("org.sqlite.JDBC");
      c = DriverManager.getConnection("jdbc:sqlite:database.db");
      c.setAutoCommit(false);
      LOGGER.info("Opened database successfully");

      stmt = c.createStatement();
      rs = stmt.executeQuery( "SELECT * FROM chat_" + id_contact + ";" );
      

   } catch ( Exception e ) {
      LOGGER.error( e.getClass().getName() + ": " + e.getMessage() );

   }
   LOGGER.info("Operation done successfully");
   return rs;
  }

  /**
   * Removes a specific message from the conversation history.
   * <p>
   * Identifies the message to be deleted based on its timestamp.
   * </p>
   *
   * @param id_contact The unique identifier of the contact (identifies the table).
   * @param timestamp  The exact time of the message to be deleted.
   */
  public static void deleteChat(String id_contact, LocalTime timestamp) {
      Connection c = null;
      PreparedStatement pstmt = null; 
      
      try {
         Class.forName("org.sqlite.JDBC");
         c = DriverManager.getConnection("jdbc:sqlite:database.db");
         c.setAutoCommit(false);
         LOGGER.info("Opened database successfully");

         String sql = "DELETE from chat_" + id_contact + " where timestamp = ?";
         
         pstmt = c.prepareStatement(sql);
         
         pstmt.setString(1, timestamp.toString()); 

         int rowAffected = pstmt.executeUpdate();
         LOGGER.debug("Number of messages deleted : " + rowAffected);

         c.commit();
         
         pstmt.close();
         c.close();
         
      } catch ( Exception e ) {
         LOGGER.error(e.getClass().getName() + ": " + e.getMessage());
         throw new RuntimeException(e);
      }
      LOGGER.info("Operation done successfully");
   }
}