package model;

public abstract class Item {
   String name;
   String image;
   int price;
   
   public String getName(){
    return name;
   }

   public String getImage(){
    return image;
   }

   public int getPrice(){
    return price;
   }

}
