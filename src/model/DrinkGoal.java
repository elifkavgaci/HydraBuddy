package model;

import java.util.Objects;

public class DrinkGoal {
    private final Beverage beverage;
    private int targetMl;
    private final boolean isLimit;

    //constructor
    public DrinkGoal(Beverage beverage, int targetMl, boolean isLimit){
        //beverage zaten dolu çünkü en başta herkese water atanıyor ama nolur nolmaz 
        // DrinkRecord constructorına null gönderilirse diye önlem amaçlı yazdım.
        this.beverage = Objects.requireNonNull(beverage, "Beverage is required.");
        this.isLimit = isLimit;
        setTargetMl(targetMl);
    }

    public Beverage getBeverage(){
        return beverage;
    }

    public boolean getIsLimit(){
        return isLimit;
    }

    public void setTargetMl(int amount){
        //warns if the user enters a negative amount or 0.
        if (amount <= 0) {
            throw new IllegalArgumentException("Target amount must be positive.");
        }
        targetMl = amount;
    }

    public int getTargetMl(){
        return targetMl;
    }

    //getProgress oran döndürür.
    public double getProgress(int consumedMl){
        return (double)consumedMl / targetMl;
    }

    public boolean isReached(int consumedMl){
        return consumedMl >= targetMl;
    }

}
