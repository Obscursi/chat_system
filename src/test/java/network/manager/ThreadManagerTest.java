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
            taskDone.set(true);
        };

        Thread thread = ThreadManager.startThread(simpleTask);

        thread.join(2000);

        assertTrue(taskDone.get(), "The task should have set the boolean to true");
    }

    @Test
    void testStartThreadException() throws InterruptedException {
        AtomicReference<Throwable> errorCaught = new AtomicReference<>();

        Runnable tacheKiPlante = () -> {
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
            }
            throw new RuntimeException("Boum !");
        };

        Thread thread = ThreadManager.startThread(tacheKiPlante);

        thread.setUncaughtExceptionHandler((t, e) -> errorCaught.set(e));

        thread.join(1000);

        assertNotNull(errorCaught.get(), "The exception should have been caught");
        assertEquals("Boum !", errorCaught.get().getMessage());
    }

    @Test
    void testInterruptThread() throws InterruptedException {

        Thread thread = ThreadManager.startThread(() -> {
            try {
                Thread.sleep(5000);
            } catch (InterruptedException e) {
                // Exit the thread when interrupted
            }
        });

        Thread.sleep(50); 
        assertTrue(thread.isAlive());

        ThreadManager.interruptThread(thread);

        thread.join(1000);

        assertFalse(thread.isAlive(), "The thread should have stopped after interruption");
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