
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

    public int getTotalIntake(Beverage beverage) {
        if (beverage == null) {
            return 0;
        }

        int total = 0;
        for (DrinkRecord record : drinks) {
            if (record.getBeverage().equals(beverage)) {
                total += record.getAmountMl();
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
    
    public void setGoalCompleted(boolean goalCompleted) {
        this.goalCompleted = goalCompleted;
    }

    public ArrayList<DrinkRecord> getDrinks() {
        return drinks;
    }
}
