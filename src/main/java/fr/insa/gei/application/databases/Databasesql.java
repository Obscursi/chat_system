package fr.insa.gei.application.databases;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalTime;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Databasesql {

   private static final Logger LOGGER = LogManager.getLogger(Databasesql.class);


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

  public static void deleteChat(String id_contact, LocalTime timestamp) {
      Connection c = null;
      PreparedStatement pstmt = null; 
      
      try {
         Class.forName("org.sqlite.JDBC");
         c = DriverManager.getConnection("jdbc:sqlite:database.db");
         c.setAutoCommit(false);
         LOGGER.info("Opened database successfully");

         String sql = "DELETE from chat_" + id_contact + " where timestampe = ?";
         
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
