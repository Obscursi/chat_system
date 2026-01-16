package network.manager;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import fr.insa.gei.application.network.manager.TcpManager;

class TcpManagerTest {


    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void testCommunicationClientServer() throws InterruptedException {

        new Thread(() -> TcpManager.runServerTcp(54321)).start();

        Thread.sleep(500);//small pause so that the server is ready

        TcpManager.runClientTcp("127.0.0.1", "Message de Test Unitaire\n");
    }

    /**
     * check if even if there is no server we catch the error correctly
     */
    @Test
    void testClientConnectionRefused() {
        int portFerme = 54322; // a port where no one is listening

        assertDoesNotThrow(() -> {
            TcpManager.runClientTcp("127.0.0.1", "Message perdu\n");
        });
    }

    /**
     *check if the timeout after 10s works
     */
    @Test
    void testServerTimeout() { //j
        assertDoesNotThrow(() -> {
            TcpManager.runServerTcp(54323); 
        });
    }
}
