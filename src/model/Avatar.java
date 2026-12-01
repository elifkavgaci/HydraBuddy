package model;
import java.util.ArrayList;

public class Avatar extends Item {
    ArrayList<Accessory> equippedAccessory;
    private double headAnchorX;
    private double headAnchorY;
    private double lowerAnchorX;
    private double lowerAnchorY;

    public Avatar(String name, String image, int price, ArrayList<Accessory> equippedAccessory, double headAnchorX, double headAnchorY, double lowerAnchorX, double lowerAnchorY){
        this.name = name;
        this.image = image;
        this.price = price;

        this.headAnchorX = headAnchorX;
        this.headAnchorY = headAnchorY;
        this.lowerAnchorX = lowerAnchorX;
        this.lowerAnchorY = lowerAnchorY;
    }

    public double getHeadAnchorX() {
        return headAnchorX; 
    }
    public double getHeadAnchorY() {
        return headAnchorY;
    }
    public double getLowerAnchorX() {
        return lowerAnchorX;
    }
    public double getLowerAnchorY() {
        return lowerAnchorY;
    }
    
}
