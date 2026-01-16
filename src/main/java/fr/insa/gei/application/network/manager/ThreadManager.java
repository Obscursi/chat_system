package fr.insa.gei.application.network.manager;

/**
 * Utility class for simplifying thread management.
 * <p>
 * Provides static helper methods to easily start asynchronous tasks
 * and safely interrupt running threads without boilerplate code.
 * </p>
 */
public class ThreadManager {

    /**
     * Executes a given task asynchronously in a new background thread.
     *
     * @param task The {@link Runnable} code block (lambda or object) to be executed.
     * @return The {@link Thread} object created, allowing for further control if needed.
     */
    public static Thread startThread(Runnable task) {
        Thread thread = new Thread(task);
        thread.start();
        return thread;
    }

    /**
     * Safely signals a specific thread to stop its execution.
     * <p>
     * Checks if the thread exists and is currently alive before attempting
     * to interrupt it, preventing potential null pointer exceptions.
     * </p>
     *
     * @param thread The thread instance to be interrupted.
     */
    public static void interruptThread(Thread thread) {
        if (thread != null && thread.isAlive()) {
            thread.interrupt();
        }
    }
}