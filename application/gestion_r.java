package application;

public class gestion_r {
    public String message;
    private final String[] tab;

    public gestion_r(String m) {
        message = m;
        tab = message.split(":");
    }

    public void analyse() {

        if (tab[2].equals(tools.address)) {
            return;
        }

        switch (tab[0]) {
            case "Connect" -> {
                Connect();
            }
            
            case "Ack" -> {
                Ack();
            }
            
            case "Reject" -> {
                Reject();
            }
            
            case "Disconnect" -> {
                Disconnect();
            }

            default -> throw new AssertionError();
        }

    }

    private void Connect() {
        
        if (tab[1].equals(param.name)) {
            try {
                String m = tools.gen_message("Reject");
                udp.sendMessage(m);
            } catch (Exception e) {
                
            }
            
        }else{
            try {
                String m = tools.gen_message("Ack");
                udp.sendMessage(m);
                tools.ajoutContact(tab);
                System.out.println("On est co");
                System.out.println(param.contact);
            } catch (Exception e) {

            }  
        }
    }

    private void Ack() {
        /*param.contact.put(tab[1], tab[2] + ":" + tab[3]);
        try {
            String m = tools.gen_message("Ack");
            udp.sendMessage(m);
        } catch (Exception e) {
                
        }*/
        tools.ajoutContact(tab);
        System.out.println("On est co");
        System.out.println(param.contact);
    }

    private void Reject() {
        //param.name = "Bonjour";
        
        try {
            System.out.println("Ce Nom est pris, veuillez changez");
            param.name = changeName.askForName();
            String m = tools.gen_message("Connect");
            udp.sendMessage(m);
        } catch (Exception e) {
                
        }
    }

    private void Disconnect() {
        param.contact.remove(tab[1]);
    }

}
