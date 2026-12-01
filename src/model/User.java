package model;

import java.util.Objects;

public class User {
    private String username;
    private String email;
    private String passwordHash;
    private Profile userProfile;
    private Test myTest;
    private Coin myCoins;
    private Calendar calendar;

    public User(String username, String email, String passwordHash){
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
        userProfile = new Profile();
        myTest = new Test();
        myCoins = new Coin(20);
        this.calendar = new Calendar();
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public Test getMyTest() {
        return myTest;
    }

    public String getPassword() {
        return passwordHash;
    }

    public Profile getUserProfile() {
        return userProfile;
    }

    public Coin getMyCoins() {
        return myCoins;
    }

    public void setPasswordHash(String hash){
        this.passwordHash = hash;
    }

    public void changePassword(String newPasswordHash){
        setPasswordHash(newPasswordHash);
    }

    public Calendar getCalendar(){
        return calendar;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return Objects.equals(email, user.email);
    }

    
}
