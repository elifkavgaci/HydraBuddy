package database;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.*;
import model.User;

public class UserDAO {

    // hash the password before adding it to the database
    public static String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            return password;
        }
    }

    // does user already exist check (username and email)
    public boolean isUserExists(String email, String username) {
        String sql = "SELECT 1 FROM users WHERE LOWER(email) = LOWER(?) OR LOWER(username) = LOWER(?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, email.trim());
            pstmt.setString(2, username.trim());
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.err.println("isUserExists error: " + e.getMessage());
            return false;
        }
    }

    //creating new user 
    public boolean registerUser(String email, String username, String rawPassword) {
        String sql = "INSERT INTO users (email, username, password_hash) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, email.trim());
            pstmt.setString(2, username.trim());
            pstmt.setString(3, hashPassword(rawPassword));
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("registerUser error: " + e.getMessage());
            return false;
        }
    }

    // login test
    public User loginUser(String loginInput, String rawPassword) {
        String sql = """
            SELECT email, username, password_hash
            FROM users
            WHERE (LOWER(email) = LOWER(?) OR LOWER(username) = LOWER(?))
              AND password_hash = ?
            """;
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            String cleanInput = loginInput.trim();
            pstmt.setString(1, cleanInput);
            pstmt.setString(2, cleanInput);
            pstmt.setString(3, hashPassword(rawPassword));

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new User(
                        rs.getString("username"),
                        rs.getString("email"),
                        rs.getString("password_hash")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("loginUser error: " + e.getMessage());
        }
        return null;
    }

    // ssve test results and daily water goal to the database/drinkgoals
    public boolean saveTestResults(String email, int age, double height, double weight, String activityLevel, int targetWaterMl) {
        String updateUserSql = """
            UPDATE users
            SET age = ?, height = ?, weight = ?, activity_level = ?
            WHERE email = ?
            """;

        // update if exist, otherwise add new linw
        String upsertGoalSql = """
            INSERT INTO drink_goals (user_email, beverage_name, target_ml, is_limit)
            VALUES (?, 'Water', ?, 0)
            ON CONFLICT(user_email, beverage_name)
            DO UPDATE SET target_ml = excluded.target_ml
            """;

        try (Connection conn = DatabaseManager.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement userStmt = conn.prepareStatement(updateUserSql);
                 PreparedStatement goalStmt = conn.prepareStatement(upsertGoalSql)) {

                userStmt.setInt(1, age);
                userStmt.setDouble(2, height);
                userStmt.setDouble(3, weight);
                userStmt.setString(4, activityLevel);
                userStmt.setString(5, email);
                userStmt.executeUpdate();

                goalStmt.setString(1, email);
                goalStmt.setInt(2, targetWaterMl);
                goalStmt.executeUpdate();

                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                System.err.println("saveTestResults transaction error: " + e.getMessage());
                return false;
            }
        } catch (SQLException e) {
            System.err.println("saveTestResults error: " + e.getMessage());
            return false;
        }
    }

    public static boolean changePassword(String email, String newPassword) throws SQLException {
        Connection conn = DatabaseManager.getConnection();
        String sql = "UPDATE users SET password_hash = ? WHERE email = ?";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, hashPassword(newPassword));
        stmt.setString(2, email);

        int rowsAffected = stmt.executeUpdate();
        stmt.close();
        conn.close();

        if (rowsAffected > 0) {
            return true;
        } else {
            return false;
        }
    }
}
