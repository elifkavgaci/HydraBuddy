package model;

import java.time.LocalDateTime;

public class Comment {
    private User sender;
    private String message;
    private LocalDateTime time;

    public Comment(User sender, String message){
        this.sender = sender;
        this.message = message;
        time = LocalDateTime.now();
    }

    public User getSender(){
        return sender;
    }

    public String getMessage(){
        return message;
    }

    public LocalDateTime getTime(){
        return time;
    }
}
