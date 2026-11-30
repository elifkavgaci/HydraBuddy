package model;
public abstract class Item {
   String name;
   String image;
   int price;
   boolean isOwned;
   
   public String getName(){
    return name;
   }

   public String getImage(){
    return image;
   }

   public int getPrice(){
    return price;
   }

   public boolean isOwned(){
      return isOwned;
   }

   public void setOwned(boolean owned){
      this.isOwned = owned;
   }

}
