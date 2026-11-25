package model;

import java.time.LocalDateTime;
import java.util.Objects;

public class DrinkRecord {
    private final Beverage beverage;
    private final int amountMl;
    private final LocalDateTime time;

    //constructor
    public DrinkRecord(Beverage beverage, int amountMl, LocalDateTime time){
        //if the user enters a negative amount or 0.
        if (amountMl <= 0) {
            throw new IllegalArgumentException("Drink amount must be positive.");
        }
        //beverage zaten dolu çünkü en başta herkese water atanıyor ama nolur nolmaz 
        // DrinkGoal constructorına null gönderilirse diye önlem amaçlı yazdım.
        this.beverage = Objects.requireNonNull(beverage, "Beverage is required.");
        this.amountMl = amountMl;
        this.time = Objects.requireNonNull(time, "Record time is required.");
    }

    public Beverage getBeverage(){
        return beverage;
    }

    public int getAmountMl(){
        return amountMl;
    }

    public LocalDateTime getTime(){
        return time;
    }
}
