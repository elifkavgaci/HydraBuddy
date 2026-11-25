package model;

public abstract class Beverage{

    private final String name;
    private final String img;

    //Constructor
    public Beverage (String name, String img){
        this.name = name;
        this.img = img;
    }

    public String getName(){
        return name;
    }

    public String getImg(){
        return img;
    }

}
