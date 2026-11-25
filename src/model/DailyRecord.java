
package model;

import java.time.LocalDate;
import java.util.ArrayList;

public class DailyRecord {
    private LocalDate date;
    private ArrayList<DrinkRecord> drinks;
    private boolean goalCompleted;

    public DailyRecord(LocalDate date) {
        drinks = new ArrayList<>();
        this.date = date;
    }

    public void addDrink(DrinkRecord record){
        drinks.add(record);
    }

    public int getTotalIntake(Beverage beverage){
        int total = 0;
        for(int i = 0; i < drinks.size(); i++){
            if(drinks.get(i).getBeverage().equals(beverage)){//CHECK ARE THEY SAME OBJECT
                total += drinks.get(i).getAmountMl();
                return total;
            }
        }
        return total;
    }

    public boolean isGoalCompleted(){
        return goalCompleted;
    }

    public LocalDate getDate(){
        return date;
    }
}
