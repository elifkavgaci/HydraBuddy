package model;

public class Test {
    private int age;
    private double height;
    private double weight;
    private int activitylevel;

    public Test(){};

    public Test(int age, double height, double weight, int act) {
        this.age = age;
        this.height = height;
        this.weight = weight;
        this.activitylevel = act;
    }

    public int calculateRecommendedGoal(){
        if (weight <= 0) {
            return 2000;
        }

        double baseGoal = weight * 35.0;

        
            switch (activitylevel) {
                case 1:
                    baseGoal += 0;
                    break;
                case 2:
                    baseGoal += 250;
                    break;
                case 3:
                    baseGoal += 500;
                    break;
                case 4:
                    baseGoal += 750;
                    break;
            }
        

        return (int) (Math.round(baseGoal / 50.0) * 50);
    }

    public void updateMyAnswers(int age, double height, double weight, int act){
        this.age = age;
        this.height = height;
        this.weight = weight;
        this.activitylevel = act;
    }

    public int getAge() {
        return age;
    }

    public double getHeight() {
        return height;
    }

    public double getWeight() {
        return weight;
    }

    public int getActivityLevel() {
        return activitylevel;
    }
}
