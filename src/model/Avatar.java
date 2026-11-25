package model;

import java.util.ArrayList;

public class Avatar extends Item {
    private ArrayList<Accessory> equippedAccessory;

    public Avatar(String name, String image, int price, ArrayList<Accessory> equippedAccessory){
        super(name, image, price);
        this.equippedAccessory = (equippedAccessory != null) ? equippedAccessory : new ArrayList<>();
    }
    
    public ArrayList<Accessory> getEquippedAccessory() {
        return equippedAccessory;
    }

    public void equipAccessory(Accessory accessory) {
        if (accessory != null && !equippedAccessory.contains(accessory)) {
            equippedAccessory.add(accessory);
        }
    }

    public void removeAccessory(Accessory accessory) {
        equippedAccessory.remove(accessory);
    }
}
