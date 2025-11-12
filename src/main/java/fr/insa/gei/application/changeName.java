package fr.insa.gei.application;

import java.util.NoSuchElementException;
import java.util.Scanner;


public class changeName {
    public static final Scanner scanner = new Scanner(System.in);
    
    public static String askForName() {

        String name="";
        boolean incorrectName =true;

        
        while (incorrectName){
            System.out.print("Entrez votre nom : ");
            try {
                name = scanner.nextLine(); // Lecture du l'input user
            }catch (NoSuchElementException e) {
                System.out.println("pas de ligne à lire");
            }

             if (!name.equals("")){ //on pourrait gérer ici d'autres noms incorrects
                incorrectName=false;
             }else {
                System.out.println("Il faut un nom !");
             }

        }

        System.out.println("Bonjour, " + name);


        return name;
    
    }

}