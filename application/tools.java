package application;


import java.net.InetSocketAddress;
import java.net.Socket;

public class tools {

    public static String address;
    
    public static String gen_message(String type) throws Exception{
        String res = type;



        Socket socket1 = new Socket();

        socket1.connect(new InetSocketAddress("google.com", 80));
        String addresse = socket1.getLocalAddress().getHostAddress();
        String port = param.tcp_port;

        address = addresse;

        socket1.close();

        return res + ":"+ param.name + ":" + addresse + ":" + port;
            
        

    }

    public static void ajoutContact(String[] parseM) {
        String ip = parseM[2] + ":" + parseM[3];

        if (param.contact.containsKey(ip)){
            if (!(param.contact.get(ip).equals(parseM[1]))) {
                param.contact.put(ip, parseM[1]);
        
                String name = param.contact.get(ip);

                param.contact.replace(ip, parseM[1]);

                System.out.println("Changement de Nom !!!! : " + name + " ----> " + parseM[1]);
            }
        }else{
            param.contact.put(ip, parseM[1]);
        }
    }
}
