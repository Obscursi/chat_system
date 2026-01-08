package fr.insa.gei.application.databases;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

//  Long ID, String name, String ipAddress, String tcpPort


public class Databasesql {

   public static void createDiscussionTable(String contactName) {
      Connection c = null;
      Statement stmt = null;
      
      try {
         Class.forName("org.sqlite.JDBC");
         c = DriverManager.getConnection("jdbc:sqlite:database.db");
         System.out.println("Opened database successfully");

         stmt = c.createStatement();
         String sql = "CREATE TABLE IF NOT EXISTS MESSAGES" +  contactName + "( " + 
                "id_contact PRIMARY KEY INTEGER NOT NULL," +
                "expediteur VARCHAR(50) NOT NULL," +
                "contenu TEXT NOT NULL," +
                "date_envoi TIMESTAMP PRIMARY KEY DEFAULT CURRENT_TIMESTAMP,";
         stmt.executeUpdate(sql);
         stmt.close();
         c.close();
      } catch ( Exception e ) {
         System.err.println( e.getClass().getName() + ": " + e.getMessage() );
         System.exit(0);
      }
      System.out.println("Table created successfully");
   }

   public static void insertDiscussion(Long ID, String contactName, String expediteur, String Message) {
      Connection c = null;
      Statement stmt = null;
      
      try {
         Class.forName("org.sqlite.JDBC");
         c = DriverManager.getConnection("jdbc:sqlite:database.db");
         c.setAutoCommit(false);
         System.out.println("Opened database successfully");

         stmt = c.createStatement();
         String sql = "INSERT INTO MESSAGES" + contactName +  "(is_contact, expediteur, contenu) " +
                        "VALUES (" + ID + "," + expediteur + "," + Message + ");"; 
         stmt.executeUpdate(sql);

         stmt.close();
         c.commit();
         c.close();
      } catch ( Exception e ) {
         System.err.println( e.getClass().getName() + ": " + e.getMessage() );
         System.exit(0);
      }
      System.out.println("Records created successfully");
   }


   public static ResultSet selectDiscussion( String id_contact) {

   Connection c = null;
   Statement stmt = null;
   ResultSet rs = null;
   try {
      Class.forName("org.sqlite.JDBC");
      c = DriverManager.getConnection("jdbc:sqlite:test.db");
      c.setAutoCommit(false);
      System.out.println("Opened database successfully");

      stmt = c.createStatement();
      rs = stmt.executeQuery( "SELECT * FROM MESSAGES WHERE id_contact =" + id_contact + ";" );
      stmt.close();
      c.close();
      

   } catch ( Exception e ) {
      System.err.println( e.getClass().getName() + ": " + e.getMessage() );
      System.exit(0);
   }
   System.out.println("Operation done successfully");
   return rs;
  }

  public static void deleteDiscussion( String id_contact ) {
      Connection c = null;
      Statement stmt = null;
      
      try {
         Class.forName("org.sqlite.JDBC");
         c = DriverManager.getConnection("jdbc:sqlite:test.db");
         c.setAutoCommit(false);
         System.out.println("Opened database successfully");

         stmt = c.createStatement();
         String sql = "DELETE from MESSAGES where id_contact=" + id_contact +";";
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
