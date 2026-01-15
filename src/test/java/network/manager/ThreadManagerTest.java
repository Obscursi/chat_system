package network.manager;

import fr.insa.gei.application.network.manager.ThreadManager;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class ThreadManagerTestSimple {

    @Test
    void testStartThreadNominal() throws InterruptedException {

        AtomicBoolean taskDone = new AtomicBoolean(false);

        Runnable simpleTask = () -> {
            taskDone.set(true); //we set the boolean to true
        };

        Thread thread = ThreadManager.startThread(simpleTask);

        thread.join(2000);

        assertTrue(taskDone.get(), "La tâche aurait dû passer le booléen à true");
    }

    @Test
    void testStartThreadException() throws InterruptedException {
        AtomicReference<Throwable> errorCaught = new AtomicReference<>();

        Runnable tacheKiPlante = () -> {
            try {
                Thread.sleep(500); //to let the UncaughtExceptionHandler get caught
            } catch (InterruptedException e) {
            }
            throw new RuntimeException("Boum !");
        };

        Thread thread = ThreadManager.startThread(tacheKiPlante);

        thread.setUncaughtExceptionHandler((t, e) -> errorCaught.set(e)); //we get there before the task because of the sleep

        thread.join(1000); //we let the thread finish (should crash)

        assertNotNull(errorCaught.get(), "L'exception aurait dû être récupérée");
        assertEquals("Boum !", errorCaught.get().getMessage());
    }

    @Test
    void testInterruptThread() throws InterruptedException {

        Thread thread = ThreadManager.startThread(() -> {
            try {
                Thread.sleep(5000);
            } catch (InterruptedException e) {
                //we should get an interruption
            }
        });

        Thread.sleep(50); 
        assertTrue(thread.isAlive());

        ThreadManager.interruptThread(thread); //interrupt the Thread

        thread.join(1000);

        assertFalse(thread.isAlive(), "Le thread aurait dû s'arrêter après l'interruption"); //should be dead
    }

    @Test
    void testEdgeCasesNulls() {        
        
        assertDoesNotThrow(() -> {
            Thread t = ThreadManager.startThread(null);
            t.join();
        });

        assertDoesNotThrow(() -> {
            ThreadManager.interruptThread(null);
        });
    }
}