package fr.insa.gei.application.network.messages;

import java.time.LocalTime;

public class Message {
    private String message;
    private long authorId;
    private LocalTime timestamp;


    public Message (String message, long authorId, LocalTime timestamp){
        this.message=message;
        this.authorId=authorId;
        this.timestamp=timestamp;
    }


    public Message (String message,LocalTime timestamp){ // we don't need the id of the author when we store the message in a discussion
        this.message=message;
        this.timestamp=timestamp;
    }

    public LocalTime getTimestamp(){
        return timestamp;
    }

    public String getMessage(){
        return message;
    }

    public long getAuthorId(){
        return authorId;
    }


}
