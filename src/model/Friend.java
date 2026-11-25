package model;

import java.time.LocalDate;
import java.util.Objects;

public class Friend {
    private User user;
    private LocalDate dateAdded;

    public Friend(User user){
        this.user = Objects.requireNonNull(user, "User cannot be null.");
        dateAdded = LocalDate.now();
    }

    public Friend(User user, LocalDate dateAdded) {
        this.user = Objects.requireNonNull(user, "User cannot be null.");
        this.dateAdded = (dateAdded != null) ? dateAdded : LocalDate.now();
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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Friend friend = (Friend) o;
        return Objects.equals(user, friend.user);
    }
}