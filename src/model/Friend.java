package model;

import java.time.LocalDate;

public class Friend {
    private User user;
    private LocalDate dateAdded;

    public Friend(User user){
        this.user = user;
        dateAdded = LocalDate.now();
    }

    public User getUser(){
        return user;
    }

    public LocalDate getDateAdded(){
        return dateAdded;
    }

    public String getUsername(User user){
        return user.getUsername();
    }
}