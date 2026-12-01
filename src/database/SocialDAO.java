package database;

import java.sql.*;
import java.time.*;
import java.util.*;
import model.Comment;
import model.Friend;
import model.User;

public class SocialDAO {

    public static class LeaderboardEntry {
        private final User user;
        private final int streak;

        public LeaderboardEntry(User user, int streak) {
            this.user = user;
            this.streak = streak;
        }

        public User getUser() {
            return user;
        }

        public int getStreak() {
            return streak;
        }
    }

    public User getUserByEmail(String email) {
        String sql = "SELECT email, username, password_hash, coins FROM users WHERE email = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, email);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToUser(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("getUserByEmail error: " + e.getMessage());
        }
        return null;
    }

    public List<User> searchUsers(String query, String excludeEmail) {
        List<User> results = new ArrayList<>();
        String sql = """
            SELECT email, username, password_hash, coins
            FROM users
            WHERE (LOWER(username) LIKE LOWER(?) OR LOWER(email) LIKE LOWER(?))
              AND email != ?
            ORDER BY username ASC
            """;

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            String pattern = "%" + query.trim() + "%";
            pstmt.setString(1, pattern);
            pstmt.setString(2, pattern);
            pstmt.setString(3, excludeEmail);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    results.add(mapResultSetToUser(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("searchUsers error: " + e.getMessage());
        }
        return results;
    }

    public List<String> getUserBadges(String userEmail) {
        List<String> badges = new ArrayList<>();
        String sql = "SELECT badge_name FROM user_badges WHERE user_email = ? ORDER BY badge_name ASC";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, userEmail);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    badges.add(rs.getString("badge_name"));
                }
            }
        } catch (SQLException e) {
            System.err.println("getUserBadges error: " + e.getMessage());
        }
        return badges;
    }


    public boolean addFriend(String userEmail, String friendEmail) {
        if (userEmail == null || friendEmail == null || userEmail.equalsIgnoreCase(friendEmail)) {
            return false;
        }
        String sql = "INSERT OR IGNORE INTO friends (user_email, friend_email, date_added) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, userEmail);
            pstmt.setString(2, friendEmail);
            pstmt.setString(3, LocalDate.now().toString());

            boolean added = pstmt.executeUpdate() > 0;
            if (added) {
                DatabaseManager.giveBadge(userEmail, "Social Butterfly");
            }
            return added;
        } catch (SQLException e) {
            System.err.println("addFriend error: " + e.getMessage());
            return false;
        }
    }

    public boolean removeFriend(String userEmail, String friendEmail) {
        String sql = "DELETE FROM friends WHERE user_email = ? AND friend_email = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, userEmail);
            pstmt.setString(2, friendEmail);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("removeFriend error: " + e.getMessage());
            return false;
        }
    }

    public boolean areFriends(String userEmail, String friendEmail) {
        String sql = "SELECT 1 FROM friends WHERE user_email = ? AND friend_email = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, userEmail);
            pstmt.setString(2, friendEmail);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.err.println("areFriends error: " + e.getMessage());
            return false;
        }
    }

    public List<Friend> getFriends(String userEmail) {
        List<Friend> friends = new ArrayList<>();
        String sql = """
            SELECT u.email, u.username, u.password_hash, u.coins, f.date_added
            FROM friends f
            JOIN users u ON f.friend_email = u.email
            WHERE f.user_email = ?
            ORDER BY u.username ASC
            """;

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, userEmail);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    User friendUser = mapResultSetToUser(rs);
                    LocalDate dateAdded = LocalDate.parse(rs.getString("date_added"));
                    friends.add(new Friend(friendUser, dateAdded));
                }
            }
        } catch (SQLException e) {
            System.err.println("getFriends error: " + e.getMessage());
        }
        return friends;
    }


    public boolean addComment(String profileEmail, String senderEmail, String message) {
        if (message == null || message.trim().isEmpty()) {
            return false;
        }
        String sql = "INSERT INTO comments (profile_email, sender_email, message, created_at) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, profileEmail);
            pstmt.setString(2, senderEmail);
            pstmt.setString(3, message.trim());
            pstmt.setString(4, LocalDateTime.now().toString());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("addComment error: " + e.getMessage());
            return false;
        }
    }

    public List<Comment> getComments(String profileEmail) {
        List<Comment> comments = new ArrayList<>();
        String sql = """
            SELECT u.email, u.username, u.password_hash, u.coins, c.message, c.created_at
            FROM comments c
            JOIN users u ON c.sender_email = u.email
            WHERE c.profile_email = ?
            ORDER BY c.created_at DESC
            """;

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, profileEmail);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    User sender = mapResultSetToUser(rs);
                    String message = rs.getString("message");
                    LocalDateTime createdAt = LocalDateTime.parse(rs.getString("created_at"));
                    comments.add(new Comment(sender, message, createdAt));
                }
            }
        } catch (SQLException e) {
            System.err.println("getComments error: " + e.getMessage());
        }
        return comments;
    }


    public int calculateCurrentStreak(String userEmail) {
        Set<LocalDate> completedDates = new HashSet<>();
        String sql = """
            SELECT record_date
            FROM daily_records
            WHERE user_email = ? AND goal_completed = 1
            """;

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, userEmail);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    completedDates.add(LocalDate.parse(rs.getString("record_date")));
                }
            }
        } catch (SQLException e) {
            System.err.println("calculateCurrentStreak error: " + e.getMessage());
            return 0;
        }

        LocalDate today = LocalDate.now();
        LocalDate checkDate = completedDates.contains(today) ? today : today.minusDays(1);

        int streak = 0;
        while (completedDates.contains(checkDate)) {
            streak++;
            checkDate = checkDate.minusDays(1);
        }
        return streak;
    }

    public List<LeaderboardEntry> getLeaderboard(String userEmail) {
        List<LeaderboardEntry> entries = new ArrayList<>();

        User self = getUserByEmail(userEmail);
        if (self != null) {
            entries.add(new LeaderboardEntry(self, calculateCurrentStreak(userEmail)));
        }

        for (Friend friend : getFriends(userEmail)) {
            User friendUser = friend.getUser();
            int streak = calculateCurrentStreak(friendUser.getEmail());
            entries.add(new LeaderboardEntry(friendUser, streak));
        }

        entries.sort(Comparator.comparingInt(LeaderboardEntry::getStreak).reversed()
                .thenComparing(e -> e.getUser().getUsername(), String.CASE_INSENSITIVE_ORDER));
        return entries;
    }


    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        String email = rs.getString("email");
        String username = rs.getString("username");
        String passwordHash = rs.getString("password_hash");

        User user = new User(username, email, passwordHash);
        return user;
    }

    public boolean deleteComment(String profileEmail, String senderEmail, String createdAt) {
        String sql = "DELETE FROM comments WHERE profile_email = ? AND sender_email = ? AND created_at = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, profileEmail);
            pstmt.setString(2, senderEmail);
            pstmt.setString(3, createdAt);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("deleteComment error: " + e.getMessage());
            return false;
        }
    }

        
}