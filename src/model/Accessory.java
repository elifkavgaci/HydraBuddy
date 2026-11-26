package model;

public class Accessory extends Item {
    private String category;

    public Accessory(String name, String image, int price, String category){
        super(name, image, price);
        this.category = category;
    }

    public String getCategory(){
        return category;
    }
}
