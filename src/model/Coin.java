package model;

public class Coin {
    private int balance = 0;

    public Coin(int balance){
        if (balance < 0) {
            throw new IllegalArgumentException("Initial balance cannot be negative.");
        }
        this.balance = balance;
    }

    public int getBalance(){
        return balance;
    }

    public void addCoins(int amount){
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive.");
        }
        balance = Math.addExact(balance, amount);
    }

    public boolean spendCoins(int amount){
       if (amount <= 0 || amount > balance) {
            return false;
        }
        balance -= amount;
        return true; 
    }
}
