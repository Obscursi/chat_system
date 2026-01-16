package network.manager;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.AfterEach;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import org.junit.jupiter.api.Test;

import fr.insa.gei.application.network.manager.TcpManager;

public class TcpManagerTest {

    private static final int TEST_PORT = 55555;
    private Thread serverThread;

    @AfterEach
    public void tearDown() {
        if (serverThread != null && serverThread.isAlive()) {
            serverThread.interrupt();
        }
    }
    
    @Test
    public void testServerReceivesMessage() throws InterruptedException, IOException {
        CountDownLatch serverStarted = new CountDownLatch(1);

        serverThread = new Thread(() -> {
            serverStarted.countDown();

            TcpManager.runServerTcp(TEST_PORT);
        });
        serverThread.start();

        serverStarted.await(1, TimeUnit.SECONDS);
        Thread.sleep(500);

        try (Socket clientSocket = new Socket("localhost", TEST_PORT);
             PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true)) {
            
            assertTrue( clientSocket.isConnected(),"The client should connect to the server");
            
            out.println("Hello World Test");
        }

        serverThread.join(2000); 

        assertFalse(serverThread.isAlive(), "The server thread should have stopped after processing the client");
    }

    @Test
    public void testServerTimeout() throws InterruptedException {
        long startTime = System.currentTimeMillis();

        serverThread = new Thread(() -> {
            TcpManager.runServerTcp(TEST_PORT);
        });
        serverThread.start();

        serverThread.join(6000);

        long duration = System.currentTimeMillis() - startTime;

        assertFalse(serverThread.isAlive(),"The server should have stopped by itself after timeout");
        assertTrue(duration >= 5000,"The timeout must last at least 5000ms");
    }

    @Test
    public void testServerHandleEmptyConnection() throws InterruptedException, IOException {
        serverThread = new Thread(() -> TcpManager.runServerTcp(TEST_PORT));
        serverThread.start();
        Thread.sleep(500);


        try (Socket clientSocket = new Socket("localhost", TEST_PORT)) {
        }

        serverThread.join(2000);
        assertFalse(serverThread.isAlive(), "The server must handle the abrupt disconnection without remaining blocked");
    }

    @Test
    public void testPortAlreadyInUse() throws IOException, InterruptedException {
        try (ServerSocket blocker = new ServerSocket(TEST_PORT)) {
            
            serverThread = new Thread(() -> TcpManager.runServerTcp(TEST_PORT));
            serverThread.start();
            
            serverThread.join(1000);
            assertFalse(serverThread.isAlive(),"The server thread should stop if the port is already in use");
        }
    }

    @Test
    public void testRunClientTcpConnectionRefused() {
        
        try {
            TcpManager.runClientTcp("127.0.0.1", "Message Test");
        } catch (Exception e) {
            fail("The method runClientTcp should not throw an exception, it must log them.");
        }
    }
 
    @Test
    public void testServerHugeMessage() throws InterruptedException, IOException {
        serverThread = new Thread(() -> TcpManager.runServerTcp(TEST_PORT));
        serverThread.start();
        Thread.sleep(200);

        try (Socket clientSocket = new Socket("localhost", TEST_PORT);
             PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true)) {
            
            StringBuilder hugeMsg = new StringBuilder();
            for(int i=0; i<1000; i++) hugeMsg.append("DATA ");
            
            out.println(hugeMsg.toString());
        }

        serverThread.join(2000);
        assertFalse(serverThread.isAlive());
    }
}