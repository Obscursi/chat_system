package network.manager;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import fr.insa.gei.application.network.manager.TcpManager;

public class TcpManagerTest {

    private static final int TEST_PORT = 55555;
    privateThread serverThread;

    @BeforeAll
    public static void setUp() {
        // Nettoyage avant chaque test si nécessaire
    }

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
            
            assertTrue( clientSocket.isConnected(),"Le socket client devrait être connecté");
            
            out.println("Hello World Test");
        }

        serverThread.join(2000); 

        assertFalse(serverThread.isAlive(), "Le thread serveur devrait s'être arrêté après avoir traité le client");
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

        assertFalse(serverThread.isAlive(),"Le serveur aurait dû s'arrêter tout seul");
        assertTrue(duration >= 5000,"Le timeout doit durer au moins 5000ms");
    }

    @Test
    public void testServerHandleEmptyConnection() throws InterruptedException, IOException {
        serverThread = new Thread(() -> TcpManager.runServerTcp(TEST_PORT));
        serverThread.start();
        Thread.sleep(500);


        try (Socket clientSocket = new Socket("localhost", TEST_PORT)) {
        }

        serverThread.join(2000);
        assertFalse(serverThread.isAlive(), "Le serveur doit gérer la déconnexion abrupte sans rester bloqué");
    }

    @Test
    public void testPortAlreadyInUse() throws IOException, InterruptedException {
        try (ServerSocket blocker = new ServerSocket(TEST_PORT)) {
            
            serverThread = new Thread(() -> TcpManager.runServerTcp(TEST_PORT));
            serverThread.start();
            
            serverThread.join(1000);
            assertFalse(serverThread.isAlive(),"Le thread serveur doit s'arrêter si le port est occupé");
        }
    }

    @Test
    public void testRunClientTcpConnectionRefused() {
        
        try {
            TcpManager.runClientTcp("127.0.0.1", "Message Test");
        } catch (Exception e) {
            fail("La méthode runClientTcp ne devrait pas remonter d'exception, elle doit les logger.");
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