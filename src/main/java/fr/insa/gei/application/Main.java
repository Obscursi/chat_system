package fr.insa.gei.application;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketException;


public class Main {

    private static class Listener extends Thread implements Runnable{
        private User user;

        public Listener (User u){
            this.user = u;
        }

        public User getUser() {
            return user;
        }


        @Override
        public void run(){
            DatagramSocket socket=null;
                try {
                   socket = new DatagramSocket(12345);
                } catch (SocketException e) {
                    System.out.println("SocketException catch !");
                }


            boolean running = true;
            byte[] buf = new byte[256];

            while (running) {
                DatagramPacket inPacket  = new DatagramPacket(buf, buf.length);
                try {
                    socket.receive(inPacket);
                } catch (IOException e) {
                    System.out.println("socket.receive raised an exception!");
                }

                InetAddress senderAddress = inPacket.getAddress();
                String received = new String(inPacket.getData(), 0, inPacket.getLength());

                Socket socket1 = new Socket();

                try {

                    socket1.connect(new InetSocketAddress("google.com", 80));
                    String addresse = socket1.getLocalAddress().getHostAddress();
                    socket1.close();

                    if (!((senderAddress.toString()).equals("/" + addresse))){ // Slash parce que senderAddresse met un slash avant les adresse avec le if pour pas afficher nos propres messages
                        System.out.println("Nous sommes connectés avec : " + received + " et son adresse IP est : " + senderAddress.toString());
                    }
                    gestion_r message = new gestion_r(received);
                    message.analyse(this.getUser());
                }catch (Exception e){}

            }
            socket.close();
        }

    }

   


    public static void main(String[] args) throws IOException {
        User moi = new User();
        Listener serverThread = new Listener(moi);
        
        serverThread.start(); //normalement threadserver est un nouveau thread créé et pas le current avec .start
        
        try {
            
            udp.sendMessage(tools.gen_message("Connect", moi), "255.255.255.255");
            Thread.currentThread().sleep(1000);
            moi.setName();
            udp.sendMessage(tools.gen_message("Connect", moi), "255.255.255.255");
        } catch (Exception e) {
                
        }

    }
}