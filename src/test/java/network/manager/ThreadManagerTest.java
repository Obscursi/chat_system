package network.manager;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import fr.insa.gei.application.network.manager.ThreadManager;

class ThreadManagerTest {

    @Test
    void testStartThread() throws InterruptedException {
        
        AtomicBoolean verif = new AtomicBoolean(false);
        
        Runnable fausseTacheReseau = () -> {
            verif.set(true); //changing the value of the boolean 
        };

        Thread thread = ThreadManager.startThread(fausseTacheReseau);

        assertNotNull(thread, "Le thread ne doit pas être null");
        assertTrue(thread.isAlive() || verif.get(), "Le thread doit avoir démarré");

        thread.join(1000);

        assertTrue(verif.get(), "La tâche injectée aurait dû être exécutée"); //checking if the boolean is true or not
    }

    @Test
    void testInterruptThread() {
        // Création d'un thread qui dort
        Thread thread = ThreadManager.startThread(() -> {
            try {
                Thread.sleep(3000);
            } catch (InterruptedException e) {
                // Interruption réussie
            }
        });

        // On l'interrompt
        ThreadManager.interruptThread(thread);


        assertTrue(thread.isInterrupted() || !thread.isAlive()); //we verify both because isInterrupted can be false if the thread is dead
        System.out.println("");
    }
}
