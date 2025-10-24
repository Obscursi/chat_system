package application;

import java.util.Scanner;


public class changeName {
   
    public static String askForName() {
        
        Scanner scanner = new Scanner(System.in);

        System.out.print("Entrez votre nom : ");
        String name = scanner.nextLine(); // Lecture du l'input user
        System.out.println("Bonjour, " + name);

        scanner.close();

        return name;
    
    }

}
