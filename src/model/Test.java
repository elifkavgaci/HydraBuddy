package model;

public class Test {
    private int age;
    private double height;
    private double weight;
    private String activitylevel;

    public Test(){};

    public Test(int age, double height, double weight, String act) {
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

        if (activitylevel != null) {
            switch (activitylevel.trim().toLowerCase()) {
                case "mostly sitting":
                    baseGoal += 0;
                    break;
                case "lightly active":
                    baseGoal += 250;
                    break;
                case "fairly active":
                    baseGoal += 500;
                    break;
                case "very active":
                    baseGoal += 750;
                    break;
            }
        }

        return (int) (Math.round(baseGoal / 50.0) * 50);
    }

    public void updateMyAnswers(int age, double height, double weight, String act){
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

    public String getActivityLevel() {
        return activitylevel;
    }
}
