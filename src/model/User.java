package model;

public class User {
    private String username;
    private String email;
    private String passwordHash;
    private Profile userProfile;
    private Test myTest;
    private Coin myCoins;

    public User(String username, String email, String passwordHash){
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
        userProfile = new Profile();
        myTest = new Test();
        myCoins = new Coin();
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

    
}
