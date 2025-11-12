package fr.insa.gei.application;


import java.util.HashMap;
import java.util.Map;

public class Contact {

    private static Map<String,String> contact = new HashMap<>();


    public static void addContact(String[] parseM) {
        String ip = parseM[2] + ":" + parseM[3];

        if (contact.containsKey(ip)){
            if (!(contact.get(ip).equals(parseM[1]))) {
                String name = contact.get(ip);

                System.out.println("Changement de Nom !!!! : " + name + " ----> " + parseM[1]);
                contact.replace(ip, parseM[1]);
            }
        }else{
            contact.put(ip, parseM[1]);
        }
    }

    public static void removeContact(String[] parseM) {

        String ip = parseM[2] + ":" + parseM[3];

        contact.remove(ip);

    }

    public static void viewContact() {
        
        if (!(contact.isEmpty())) {
            for (String key : contact.keySet()) {
                System.out.println(key + " => " + contact.get(key));
            }
        }else{
            System.out.println("Aucun contact trouvé");
        }
    }

    public static boolean isIn(String v){
        return contact.containsValue(v);
    }

    public static void emptyHashmap(){
        contact = new HashMap<>();
    }



}




