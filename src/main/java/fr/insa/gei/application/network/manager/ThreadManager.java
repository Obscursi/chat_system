package fr.insa.gei.application.network.manager;

public class ThreadManager {

    /**
     *
     * @param task is the code that is going to be executed
     * @return the thread 
     */
    public static Thread startThread(Runnable task) {
        Thread thread = new Thread(task);
        thread.start();
        return thread;
    }

    /**
     * Interrupt a thread
     */
    public static void interruptThread(Thread thread) {
        if (thread != null && thread.isAlive()) {
            thread.interrupt();
        }
    }
}



