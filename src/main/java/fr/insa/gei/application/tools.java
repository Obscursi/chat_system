package fr.insa.gei.application;


import java.net.InetSocketAddress;
import java.net.Socket;

public class tools {

    public static String address;
    
    public static String gen_message(String type, User user) throws Exception{
        String res = type;



        Socket socket1 = new Socket();

        socket1.connect(new InetSocketAddress("google.com", 80));
        String addresse = socket1.getLocalAddress().getHostAddress();
        String port = user.getTcp_port();

        address = addresse;

        socket1.close();

        return res + ":"+ user.getName() + ":" + addresse + ":" + port;
            
        

    }
}
