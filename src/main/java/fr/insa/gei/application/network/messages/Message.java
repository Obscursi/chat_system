package fr.insa.gei.application.network.messages;

import java.time.LocalTime;

public class Message {
    private String message;
    private String type;
    private long authorId;
    private LocalTime timestamp;


    public Message (String type, long authorId, LocalTime timestamp){
        this.type=type;
        this.authorId=authorId;
        this.timestamp=timestamp;
    }


    public Message (String type,LocalTime timestamp){ // we don't need the id of the author when we store the message in a discussion
        this.type=type;
        this.timestamp=timestamp;
    }

    public Message (String type, String message, long authorId, LocalTime timestamp){
        this.message=message;
        this.type=type;
        this.authorId=authorId;
        this.timestamp=timestamp;

    }

    public LocalTime getTimestamp(){
        return timestamp;
    }

    public String getType(){
        return type;
    }

    public String getMessage(){
        return message;
    }

    public long getAuthorId(){
        return authorId;
    }


}
