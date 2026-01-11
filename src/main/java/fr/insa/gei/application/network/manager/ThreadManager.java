package fr.insa.gei.application.network.manager;


public class ThreadManager{

    public static Thread addDiscussionClientThread(String address, int port, String Message) {

        Runnable tcpDiscussion = () -> TcpManager.runClientTcp(address,port,Message);

        Thread thread = new Thread(tcpDiscussion);
        thread.start();
        return thread;
    }
    

    public static Thread addDiscussionServerThread(int port){

        Runnable tcpDiscussion = () -> TcpManager.runServerTcp(port);

        // 2. Création et démarrage du Thread
        Thread thread = new Thread(tcpDiscussion);
        thread.start();
        return thread;
    }

    public static void interruptThread(Thread thread){
        thread.interrupt();
    }

} 

