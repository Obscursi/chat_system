package fr.insa.gei.application.GUI;

/**
 * Defines the contract for GUI components that require real-time data updates.
 * <p>
 * Classes implementing this interface allow the application to push new content
 * (like incoming messages) dynamically to the active window without reloading it.
 * </p>
 */
public interface updatableWindows {

    /**
     * Pushes new textual data to the window for display.
     *
     * @param message The content to be added to the interface (e.g., a chat message).
     */
    void updateData(String message);

    /**
     * Retrieves the unique identifier associated with this window.
     * <p>
     * This ID is typically the User ID of the contact being chatted with,
     * allowing the WindowManager to route messages to the correct window.
     * </p>
     *
     * @return The unique string identifier for this window instance.
     */
    String getWindowId();
}