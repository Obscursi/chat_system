package fr.insa.gei.application;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

public class Server {
        private ServerSocket serverSocket;

        public void start(int port) throws IOException{
            serverSocket = new ServerSocket(port);
            while (true)
                new EchoClientHandler(serverSocket.accept()).start();
        }

        public void stop() throws IOException{
            serverSocket.close();
        }

        private static class EchoClientHandler extends Thread {
            private Socket clientSocket;
            private PrintWriter out;
            private BufferedReader in;
            private double mean = 0;

            public EchoClientHandler(Socket socket) {
                this.clientSocket = socket;
            }


            @Override
            public void run(){
                try {
                    out = new PrintWriter(clientSocket.getOutputStream(), true);
                    in = new BufferedReader(
                    new InputStreamReader(clientSocket.getInputStream()));
                } catch (Exception e) {
                    System.out.println(e);
                }
                
                try{
                    
                    while (true) {
                        String inputLine = in.readLine();
                        System.out.println(inputLine);
                        if (".".equals(inputLine)) {
                            out.println("bye");
                            break;
                        }
                        int n = Integer.parseInt(inputLine);
                        if (mean != 0){
                            mean = (mean + n) / 2;
                        }else{
                            mean = n;
                        }
                        out.println("Your Average is : " + mean);
                    }
                }
                catch (Exception e) {System.out.println(e);}

                try{in.close();} catch (Exception e) {System.out.println(e);}
                out.close();
                try{clientSocket.close();} catch (Exception e) {System.out.println(e);}
                
            }
        }
    public static void main(String[] args) throws IOException{
        Server test = new Server();
        test.start(6666);
    }
}