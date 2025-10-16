package application;

public class gestion_r {
    public String message;
    private final String[] tab;

    public gestion_r(String m) {
        message = m;
        tab = message.split(":");
    }

    public void analyse() {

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
            } catch (Exception e) {
                
            }
            //send(m)
        }else{
            try {
                String m = tools.gen_message("Ack");
            } catch (Exception e) {

            }  
            
            //send(m)
        }
    }

    private void Ack() {
        param.contact.put(tab[1], tab[2] + ":" + tab[3]);
        try {
            String m = tools.gen_message("Ack");
        } catch (Exception e) {
                
        }
        //send(m)
    }

    private void Reject() {
        param.name = "Test";
        
        try {
            String m = tools.gen_message("Connect");
        } catch (Exception e) {
                
        }
        //send(m)
    }

    private void Disconnect() {
        param.contact.remove(tab[1]);
    }

}
