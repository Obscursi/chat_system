package application;

public class User {
    private String tcp_port = "8888"; //à mettre en int
    private boolean isConnected=false;
    private String name;

    public User (String name, boolean isConnected){
        this.name=name;
        this.isConnected=isConnected;
    }

    public User (String name, String tcp_port,boolean isConnected){
        this.name=name;
        this.tcp_port=tcp_port;
        this.isConnected=isConnected;
    }
}




//public static Map<String,String> contact = new HashMap<>();
//import java.util.HashMap;
//import java.util.Map;