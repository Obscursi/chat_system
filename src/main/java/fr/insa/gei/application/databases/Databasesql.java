package fr.insa.gei.application.databases;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalTime;



public class Databasesql {

   public static void createDiscussionTable(Long contactID) {
      Connection c = null;
      Statement stmt = null;
      
      try {
         Class.forName("org.sqlite.JDBC");
         c = DriverManager.getConnection("jdbc:sqlite:database.db");
         System.out.println("Opened database successfully");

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
         System.err.println( e.getClass().getName() + ": " + e.getMessage() );
         System.exit(0);
      }
      System.out.println("Table created successfully");
   }

   public static void insertDiscussion(Long ID, String contactName, String expediteur, String Message, LocalTime timestamp) {
      Connection c = null;
      // On utilise PreparedStatement au lieu de Statement
      PreparedStatement pstmt = null; 
   
      try {
         Class.forName("org.sqlite.JDBC");
         c = DriverManager.getConnection("jdbc:sqlite:database.db");
         c.setAutoCommit(false);
         System.out.println("Opened database successfully");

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
         System.err.println( e.getClass().getName() + ": " + e.getMessage() );
         // Evitez System.exit(0) ici, sinon toute l'interface se ferme à la moindre erreur SQL
         e.printStackTrace(); 
      }
      System.out.println("Records created successfully");
   }


   public static ResultSet selectDiscussion(Long id_contact) {

   Connection c = null;
   Statement stmt = null;
   ResultSet rs = null;
   try {
      Class.forName("org.sqlite.JDBC");
      c = DriverManager.getConnection("jdbc:sqlite:database.db");
      c.setAutoCommit(false);
      System.out.println("Opened database successfully");

      stmt = c.createStatement();
      rs = stmt.executeQuery( "SELECT * FROM discussion_" + id_contact + ";" );
      stmt.close();
      c.close();
      

   } catch ( Exception e ) {
      System.err.println( e.getClass().getName() + ": " + e.getMessage() );
      System.exit(0);
   }
   System.out.println("Operation done successfully");
   System.out.println("BOOOUG");
   return rs;
  }

  public static void deleteDiscussion( String id_contact, LocalTime timestamp) {
      Connection c = null;
      Statement stmt = null;
      
      try {
         Class.forName("org.sqlite.JDBC");
         c = DriverManager.getConnection("jdbc:sqlite:database.db");
         c.setAutoCommit(false);
         System.out.println("Opened database successfully");

         stmt = c.createStatement();
         String sql = "DELETE from discussion_" + id_contact + " where date_envoi=" + timestamp +";";
         stmt.executeUpdate(sql);
         c.commit();
         stmt.close();
         c.close();
      } catch ( Exception e ) {
         System.err.println( e.getClass().getName() + ": " + e.getMessage() );
         System.exit(0);
      }
      System.out.println("Operation done successfully");
   }
}
