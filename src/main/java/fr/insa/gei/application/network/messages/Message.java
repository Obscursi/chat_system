package fr.insa.gei.application.network.messages;

import java.time.LocalTime;

public class Message {
    private String message;
    private String author;

    private LocalTime timestamp;


    public Message (String message, String author, LocalTime timestamp){
        this.message=message;
        this.author=author;
        this.timestamp=timestamp;
    }



    public LocalTime getTimestamp(){
        return timestamp;
    }
}
