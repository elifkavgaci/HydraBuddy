package model;

import java.util.ArrayList;
import java.util.List;

public class Profile {
    private Avatar selectedAvatar;
    private ArrayList<Item> ownedItems;
    private ArrayList<Badge> badges;
    private ArrayList<Friend> friends;
    private ArrayList<Comment> comments;

    public Profile(){
        this.selectedAvatar = null;
        this.ownedItems = new ArrayList<>();
        this.badges = new ArrayList<>();
        this.friends = new ArrayList<>();
        this.comments = new ArrayList<>();
    }

    public Avatar getSelectedAvatar(){
        return selectedAvatar;
    }

    public void selectAvatar(Avatar avatar){
        this.selectedAvatar = avatar;
    }

    public void addFriend(Friend friend){
        if (friend != null && !friends.contains(friend)) {
            friends.add(friend);
        }
    }

    public void addBadge(Badge badge){
        if (badge != null && !badges.contains(badge)) {
            badges.add(badge);
        }
    }

    public void addItem(Item item){
        if (item != null && !ownedItems.contains(item)) {
            ownedItems.add(item);
        }
    }

    public void addComment(Comment comment){
        if (comment != null) {
            comments.add(comment);
        }
    }

    public void removeFriend(Friend friend) {
        friends.remove(friend);
    }

    public List<Item> getOwnedItems() {
        return new ArrayList<>(ownedItems);
    }

    public List<Badge> getBadges() {
        return new ArrayList<>(badges);
    }

    public List<Friend> getFriends() {
        return new ArrayList<>(friends);
    }

    public List<Comment> getComments() {
        return new ArrayList<>(comments);
    }
}
