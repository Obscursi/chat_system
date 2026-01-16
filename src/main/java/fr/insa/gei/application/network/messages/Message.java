package fr.insa.gei.application.network.messages;

import java.time.LocalTime;

/**
 * Represents a standardized unit of data exchanged across the network.
 * <p>
 * This class acts as a container (DTO - Data Transfer Object) for all information 
 * required to process an incoming request or broadcast, including the sender's identity,
 * the nature of the event (type), the content payload, and the timing of the event.
 * </p>
 */
public class Message {
    private String message;
    private String type;
    private long authorId;
    private LocalTime timestamp;


    /**
     * Constructs a status message linked to a specific user without a text payload.
     * <p>
     * Typically used for presence updates (e.g., "Connect" or "Disconnect" signals)
     * where the action type and the author's identity are sufficient information
     * for the receiver to act.
     * </p>
     *
     * @param type      The category of the message (e.g., "Connect").
     * @param authorId  The unique identifier of the user sending the message.
     * @param timestamp The exact time the message was created.
     */
    public Message (String type, long authorId, LocalTime timestamp){
        this.type=type;
        this.authorId=authorId;
        this.timestamp=timestamp;
    }


    /**
     * Constructs a minimal system message.
     * <p>
     * Used for generic system signals that do not require specific user identification
     * or additional content payload.
     * </p>
     *
     * @param type      The category of the message.
     * @param timestamp The exact time the message was created.
     */
    public Message (String type,LocalTime timestamp){
        this.type=type;
        this.timestamp=timestamp;
    }

    /**
     * Constructs a comprehensive message containing a specific data payload.
     * <p>
     * This is used when specific information needs to be transmitted alongside the
     * event type, such as negotiating a TCP port number or sending a specific alert text.
     * </p>
     *
     * @param type      The category of the message (e.g., "tcpConnection").
     * @param message   The actual content or payload (e.g., a port number as a string).
     * @param authorId  The unique identifier of the user sending the message.
     * @param timestamp The exact time the message was created.
     */
    public Message (String type, String message, long authorId, LocalTime timestamp){
        this.message=message;
        this.type=type;
        this.authorId=authorId;
        this.timestamp=timestamp;

    }

    /**
     * Retrieves the time at which this message was generated.
     *
     * @return The creation timestamp.
     */
    public LocalTime getTimestamp(){
        return timestamp;
    }

    /**
     * Retrieves the category or intent of the message.
     * <p>
     * This string is used by the application logic to determine how to process
     * the packet (e.g., whether to update a contact list or initiate a TCP socket).
     * </p>
     *
     * @return The message type descriptor.
     */
    public String getType(){
        return type;
    }

    /**
     * Retrieves the content payload of the message.
     *
     * @return The text content carried by this message, or null if none was provided.
     */
    public String getMessage(){
        return message;
    }

    /**
     * Retrieves the identity of the sender.
     *
     * @return The unique ID of the user who originated this message.
     */
    public long getAuthorId(){
        return authorId;
    }
}