package application;

public class User {
    private String tcp_port = "8888"; //à mettre en int
    private boolean isConnected=false;
    private String name;

    public User (){
        this.name=changeName.askForName();
    }

    public User (String tcp_port){
        this.name=changeName.askForName();
        this.tcp_port=tcp_port;
    }

    public String getName() {
        return name;
    }

    public void setName() {
        this.name = changeName.askForName();
    }

    public boolean getIsConnected() {
        return isConnected;
    }

    public void setIsConnected(boolean isConnected) {
        this.isConnected = isConnected;
    }

    public String getTcp_port() {
        return tcp_port;
    }

    public void setTcp_port(String tcp_port) {
        this.tcp_port = tcp_port;
    }
}




//public static Map<String,String> contact = new HashMap<>();
//import java.util.HashMap;
//import java.util.Map;