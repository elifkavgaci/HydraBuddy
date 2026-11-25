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
        return 0;
    }

    public void updateMyAnswers(int age, double height, double weight, String act){
        this.age = age;
        this.height = height;
        this.weight = weight;
        this.activitylevel = act;
    }


    
}
