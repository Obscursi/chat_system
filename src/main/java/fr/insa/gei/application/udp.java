package fr.insa.gei.application;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;


public class udp {

   

    public static void sendMessage(String name, String IP) {
        DatagramSocket socket=null;
        try {
            socket = new DatagramSocket(12346);
        } catch (SocketException e) {
            System.out.println("SocketException catch for the sender socket !");
        }
        
        String texte = name;
        
        
        byte[] buf = texte.getBytes(StandardCharsets.UTF_8);
            
        //InterfaceAddress receiverInterfaceAddress =null; // nous avons besoin d'une adresse interface pour récupérer l'adresse qu'on transformera ensuite en InetAdress
        //pour l'instant pas utilisé mais à utiliser pour que cela s'adapte à tous les réseaux 
        
        InetAddress receiverInetAddress = null; // l'adresse IP qu'on mettra dans outPacket

        try {
            receiverInetAddress= InetAddress.getByName(IP);
        } catch (UnknownHostException e) {
            System.out.println("UnknownHostException catched !");
        }        
        
        

        /*if (receiverInterfaceAddress.getBroadcast() != null) {
            receiverInetAddress = receiverInterfaceAddress.getBroadcast();
        }else {
            System.out.println("l'adresse de broadcast n'a pas pu être obtenue"); // s'il y a une erreur elle est levée avant ce message
        }*/

        int receiverPort = 12345;
        DatagramPacket outPacket = new DatagramPacket(buf, buf.length, receiverInetAddress, receiverPort); 

        try {
            socket.send(outPacket);
        } catch (IOException e) {
            System.out.println("We catched and exception for socket.send !");
        }
        
        
        socket.close();
    }


}