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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Beverage beverage = (Beverage) o;
        return name.equalsIgnoreCase(beverage.name);
    }
}