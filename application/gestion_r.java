package application;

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
        
        if (tab[1].equals(user.getName())) {
            try {
                String m = tools.gen_message("Reject", user);
                udp.sendMessage(m);
            } catch (Exception e) {
                
            }
            
        }else{
            try {
                String m = tools.gen_message("Ack", user);
                udp.sendMessage(m);
                Contact.addContact(tab);
                System.out.println("On est co");
                Contact.viewContact();
            } catch (Exception e) {

            }  
        }
    }

    private void Ack(User user) {
        user.setIsConnected(true);
        //tools.ajoutContact(tab);
        Contact.addContact(tab);
        System.out.println("On est co");
        Contact.viewContact();
    }

    private void Reject(User user) {
        //User.name = "Bonjour";
        
        try {
            System.out.println("Ce Nom est pris, veuillez changez");
            user.setName();
            String m = tools.gen_message("Connect", user);
            udp.sendMessage(m);
        } catch (Exception e) {
                
        }
    }

    private void Disconnect(User user) {
        //User.contact.remove(tab[1]);
    }

}
