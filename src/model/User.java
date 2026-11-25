package model;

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
        myCoins = new Coin(0);
        this.calendar = null;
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

    public void changePassword(){
        //after taking the new password call setpasswordhash to save
    }

    public Calendar getCalendar(){
        return calendar;
    }

    
}
