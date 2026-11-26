package model;

import database.DatabaseManager;

public class Login {
    private DatabaseManager databaseManager;

    public Login(DatabaseManager manager){
        this.databaseManager =manager;
    }

    public User register(String email, String user, String passwrd){
        return null;
    }

    public User login(String email, String password){
        return null;
    }

    public void resetPassword(String email){

    }
}
