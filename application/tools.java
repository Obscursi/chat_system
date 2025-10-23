package application;


import java.net.InetAddress;

public class tools {
    
    public static String gen_message(String type) throws Exception{
        String res = type;

        InetAddress ip = InetAddress.getLocalHost();
        String addresse = ip.getHostAddress();
        String port = param.tcp_port;

        return res + ":"+ param.name + ":" + addresse + ":" + port;
    }

}
