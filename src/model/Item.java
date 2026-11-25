package model;

public abstract class Item {
   String name;
   String image;
   int price;

   public Item(String name, String image, int price){
      this.name = name;
      this.image = image;
      this.price = price;
   }
   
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
