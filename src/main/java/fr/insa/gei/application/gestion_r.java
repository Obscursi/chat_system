package fr.insa.gei.application;

public class gestion_r {
    public String message;
    private final String[] tab;

    public gestion_r(String m) {
        message = m;
        tab = message.split(":");
    }

    public void analyse(User user) {

        if (tab[2].equals(tools.address)) {
            return;
        }

        switch (tab[0]) {
            case "Connect" -> {
                Connect(user);
            }
            
            case "Ack" -> {
                Ack(user);
            }
            
            case "Reject" -> {
                Reject(user);
            }
            
            case "Disconnect" -> {
                Disconnect(user);
            }

            default -> throw new AssertionError();
        }

    }

    private void Connect(User user) {

        System.out.println(Contact.isIn(tab[1]));
        
        if (tab[1].equals(user.getName()) || Contact.isIn(tab[1])) {
            try {
                String m = tools.gen_message("Reject", user);
                udp.sendMessage(m, tab[2]);
            } catch (Exception e) {
                
            }
            
        }else{
            try {
                String m = tools.gen_message("Ack", user);
                udp.sendMessage(m, tab[2]);
                Contact.addContact(tab);
                System.out.println("On est co");
                Contact.viewContact();
            } catch (Exception e) {

            }  
        }
    }

    private void Ack(User user) {
        user.setIsConnected(true);
        Contact.addContact(tab);
        System.out.println("On est co");
        Contact.viewContact();
    }

    private void Reject(User user) {
        //User.name = "Bonjour";
        
        Contact.emptyHashmap(); //on vide la hashmap pare qu'un reject => l'user n'est pas connecté il doit donc renvoyer sa demande de connexion, il remplira
                                //sa table de contact à ce moment là en recevant les ack de connexion

        user.setIsConnected(false);

        try {
            System.out.println("Ce Nom est pris, veuillez changez");
            user.setName();
            String m = tools.gen_message("Connect", user);
            udp.sendMessage(m, "255.255.255.255");
        } catch (Exception e) {
                
        }
    }

    private void Disconnect(User user) {
        //User.contact.remove(tab[1]);
    }

}
