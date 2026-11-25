package model;

public class Accessory extends Item {
    String category;

    public Accessory(String name, String image, int price, String category){
        this.name = name;
        this.image = image;
        this.price = price;
    }

    public String getCategory(){
        return category;
    }
}
