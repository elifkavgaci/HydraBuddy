package model;

import java.util.ArrayList;

public class Avatar extends Item {
    ArrayList<Accessory> equippedAccessory;

    public Avatar(String name, String image, int price, ArrayList<Accessory> equippedAccessory){
        this.name = name;
        this.image = image;
        this.price = price;
    }
}
