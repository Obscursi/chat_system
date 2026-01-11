package fr.insa.gei.application.network.manager;


public class ThreadManager{

    public static Thread addDiscussionClientThread(String address, int port, String Message) {

        Runnable tcpDiscussion = () -> TcpManager.runClientTcp(address,port,Message);

        Thread thread = new Thread(tcpDiscussion);
        thread.start();
        return thread;
    }
    

    public static Thread addDiscussionServerThread(int port){ //address en String car plus simple car déjà en String dans Contact
        

        Runnable tcpDiscussion = () -> TcpManager.runServerTcp(port);

        // 2. Création et démarrage du Thread
        Thread thread = new Thread(tcpDiscussion);
        thread.start();
        return thread;
    }

    public static void interruptThread(Thread thread){
        thread.interrupt(); //attention memory leak ici, il faudrait faire un finaly pour libérer la mémoire correctement
    }

} 

