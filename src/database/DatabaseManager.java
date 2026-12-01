package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import model.User;

public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:hydrabuddy.db";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    public static void initializeDatabase() {
        String[] tables = {
            """
            CREATE TABLE IF NOT EXISTS users (
                email TEXT PRIMARY KEY,
                username TEXT NOT NULL UNIQUE,
                password_hash TEXT NOT NULL,
                coins INTEGER DEFAULT 0,
                selected_avatar TEXT,
                age INTEGER DEFAULT 0,
                height REAL DEFAULT 0,
                weight REAL DEFAULT 0,
                activity_level TEXT DEFAULT 'Mostly sitting'
            );
            """,

            """
            CREATE TABLE IF NOT EXISTS drink_goals (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_email TEXT NOT NULL,
                beverage_name TEXT NOT NULL,
                target_ml INTEGER NOT NULL,
                is_limit INTEGER NOT NULL,
                UNIQUE(user_email, beverage_name),
                FOREIGN KEY (user_email) REFERENCES users(email) ON DELETE CASCADE
            );
            """,

            """
            CREATE TABLE IF NOT EXISTS daily_records (
                user_email TEXT NOT NULL,
                record_date TEXT NOT NULL,
                goal_completed INTEGER DEFAULT 0,
                PRIMARY KEY (user_email, record_date),
                FOREIGN KEY (user_email) REFERENCES users(email) ON DELETE CASCADE
            );
            """,

            """
            CREATE TABLE IF NOT EXISTS drink_records (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_email TEXT NOT NULL,
                record_date TEXT NOT NULL,
                beverage_name TEXT NOT NULL,
                amount_ml INTEGER NOT NULL,
                record_time TEXT NOT NULL,
                FOREIGN KEY (user_email) REFERENCES users(email) ON DELETE CASCADE
            );
            """,

            """
            CREATE TABLE IF NOT EXISTS user_items (
                user_email TEXT NOT NULL,
                item_name TEXT NOT NULL,
                item_type TEXT NOT NULL,
                is_equipped INTEGER DEFAULT 0,
                PRIMARY KEY (user_email, item_name),
                FOREIGN KEY (user_email) REFERENCES users(email) ON DELETE CASCADE
            );
            """,

            """
            CREATE TABLE IF NOT EXISTS user_badges (
                user_email TEXT NOT NULL,
                badge_name TEXT NOT NULL,
                PRIMARY KEY (user_email, badge_name),
                FOREIGN KEY (user_email) REFERENCES users(email) ON DELETE CASCADE
            );
            """,

            """
            CREATE TABLE IF NOT EXISTS friends (
                user_email TEXT NOT NULL,
                friend_email TEXT NOT NULL,
                date_added TEXT NOT NULL,
                PRIMARY KEY (user_email, friend_email),
                FOREIGN KEY (user_email) REFERENCES users(email) ON DELETE CASCADE,
                FOREIGN KEY (friend_email) REFERENCES users(email) ON DELETE CASCADE
            );
            """,

            """
            CREATE TABLE IF NOT EXISTS comments (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                profile_email TEXT NOT NULL,
                sender_email TEXT NOT NULL,
                message TEXT NOT NULL,
                created_at TEXT NOT NULL,
                FOREIGN KEY (profile_email) REFERENCES users(email) ON DELETE CASCADE,
                FOREIGN KEY (sender_email) REFERENCES users(email) ON DELETE CASCADE
            );
            """
        };

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
            for (String sql : tables) {
                stmt.execute(sql);
            }
            System.out.println("Database initialized successfully.");
        } catch (SQLException e) {
            System.err.println("Database initialization failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void giveCoin(String email, int amount) {
        String sql = "UPDATE users SET coins = coins + ? WHERE email = ?";
        try (Connection conn = getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, amount);
            ps.setString(2, email);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }

    }

    public static void giveBadge(String email, String badgeName) {
        String sql = "INSERT OR IGNORE INTO user_badges (user_email, badge_name) VALUES (?, ?)";
        try (Connection conn = getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, badgeName);
            if (ps.executeUpdate() > 0) {
                giveCoin(email, 25); // Rozet ilk kez açıldıysa +25 coin

            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static User findUserByEmail(String email) {
        if (email == null || email.isBlank()) return null;

        String sql = "SELECT username, email, password_hash, coins FROM users WHERE email = ?";
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:hydrabuddy.db");
            PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User user = new User(
                        rs.getString("username"),
                        rs.getString("email"),
                        rs.getString("password_hash")
                    );

                    // Constructor balance'ı 20 başlatıyor; DB'deki gerçek değeri eşitle:
                    int dbCoins = rs.getInt("coins");
                    int currentCoins = user.getBalance().getBalance(); // getter adın neyse
                    user.getBalance().addCoins(dbCoins - currentCoins);

                    return user;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}