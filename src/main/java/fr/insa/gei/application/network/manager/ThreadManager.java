package fr.insa.gei.application.network.manager;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

import fr.insa.gei.application.GUI.WindowManager;
import fr.insa.gei.application.People_Manager.User_Manager.ContactNotFound;
import fr.insa.gei.application.databases.DatabaseContactList;
import fr.insa.gei.application.network.Contact_Discovery.Udp;
import fr.insa.gei.application.network.messages.GenerateMessages;
import fr.insa.gei.application.network.manager.TcpManager;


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

