package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class Leaderboard {
    private ArrayList<User> rankedUsers;

    public Leaderboard(){
        this.rankedUsers = new ArrayList<>();
    }

    public void updateRankings(List<User> users){
        this.rankedUsers = new ArrayList<>(users);
        Collections.sort(this.rankedUsers, new Comparator<User>() {
            @Override
            public int compare(User u1, User u2){
                int streak1 = (u1.getCalendar() != null) ? u1.getCalendar().getCurrentStreak() : 0;
                int streak2 = (u2.getCalendar() != null) ? u2.getCalendar().getCurrentStreak() : 0;

                return Integer.compare(streak2, streak1);
            }
        });
    }

    public List<User> getRanking(){
        return new ArrayList<>(rankedUsers);
    }

    public int getRank(User user){
        for (int i = 0; i < rankedUsers.size(); i++){
            if (rankedUsers.get(i).equals(user)) {
                return i + 1;
            }
        }
        return -1;
    }
}