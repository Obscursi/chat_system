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


   public static void createDiscussionTable(Long contactID) {
      Connection c = null;
      Statement stmt = null;
      
      try {
         Class.forName("org.sqlite.JDBC");
         c = DriverManager.getConnection("jdbc:sqlite:database.db");
         LOGGER.info("Opened database successfully");

         stmt = c.createStatement();
         String sql = "CREATE TABLE IF NOT EXISTS discussion_" + contactID + " (" + 
             "id_contact INTEGER NOT NULL, " + // ID manuel (Ordre corrigé)
             "expediteur VARCHAR(50) NOT NULL, " +
             "contenu TEXT NOT NULL, " +
             "date_envoi TIMESTAMP PRIMARY KEY NOT NULL" + // Date manuelle (Plus de Default, plus de PK)
             ");";
         stmt.executeUpdate(sql);
         stmt.close();
         c.close();
      } catch ( Exception e ) {
         LOGGER.error( e.getClass().getName() + ": " + e.getMessage() );
      }
      LOGGER.info("Table created successfully");
   }

   public static void insertDiscussion(Long ID, String expediteur, String Message, LocalTime timestamp) {
      Connection c = null;
      // On utilise PreparedStatement au lieu de Statement
      PreparedStatement pstmt = null; 
   
      try {
         Class.forName("org.sqlite.JDBC");
         c = DriverManager.getConnection("jdbc:sqlite:database.db");
         c.setAutoCommit(false);
         LOGGER.info("Opened database successfully");

         // 1. Correction du nom de colonne : id_contact (et non is_contact)
         // 2. Utilisation de '?' pour les variables (plus sûr)
         String sql = "INSERT INTO discussion_" + ID +  " (id_contact, expediteur, contenu, date_envoi) " +
                     "VALUES (?, ?, ?, ?)"; 

         pstmt = c.prepareStatement(sql);
         
         // 3. On remplit les trous '?'
         pstmt.setLong(1, ID);
         pstmt.setString(2, expediteur);
         pstmt.setString(3, Message);
         pstmt.setString(4, timestamp.toString()); // Passez le timestamp en String

         pstmt.executeUpdate();

         pstmt.close();
         c.commit();
         c.close();
      } catch ( Exception e ) {
         LOGGER.error( e.getClass().getName() + ": " + e.getMessage() );
         // Evitez System.exit(0) ici, sinon toute l'interface se ferme à la moindre erreur SQL
         e.printStackTrace(); 
      }
      LOGGER.info("Records created successfully");
   }


   public static ResultSet selectDiscussion(Long id_contact) {

   Connection c = null;
   Statement stmt = null;
   ResultSet rs = null;
   try {
      Class.forName("org.sqlite.JDBC");
      c = DriverManager.getConnection("jdbc:sqlite:database.db");
      c.setAutoCommit(false);
      LOGGER.info("Opened database successfully");

      stmt = c.createStatement();
      rs = stmt.executeQuery( "SELECT * FROM discussion_" + id_contact + ";" );
      

   } catch ( Exception e ) {
      LOGGER.error( e.getClass().getName() + ": " + e.getMessage() );

   }
   LOGGER.info("Operation done successfully");
   return rs;
  }

  public static void deleteDiscussion(String id_contact, LocalTime timestamp) {
      Connection c = null;
      PreparedStatement pstmt = null; 
      
      try {
         Class.forName("org.sqlite.JDBC");
         c = DriverManager.getConnection("jdbc:sqlite:database.db");
         c.setAutoCommit(false);
         LOGGER.info("Opened database successfully");

         String sql = "DELETE from discussion_" + id_contact + " where date_envoi = ?";
         
         pstmt = c.prepareStatement(sql);
         
         pstmt.setString(1, timestamp.toString()); 

         int rowAffected = pstmt.executeUpdate();
         LOGGER.debug("Nombre de messages supprimés : " + rowAffected);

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
