import database.*;
import java.sql.SQLException;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

import ui.*;

public class Main {
    public static void main(String[] args) {
        database.DatabaseManager.initializeDatabase();

        try (java.sql.Connection conn = database.DatabaseManager.getConnection();
             java.sql.Statement stmt = conn.createStatement()) {

            // Test kullanıcıları
            stmt.execute("INSERT OR IGNORE INTO users (email, username, password_hash) VALUES ('elif@test.com', 'Elif Kavgacı', '1234')");
            stmt.execute("INSERT OR IGNORE INTO users (email, username, password_hash) VALUES ('pelin@test.com', 'Pelin', '1234')");
            stmt.execute("INSERT OR IGNORE INTO users (email, username, password_hash) VALUES ('nehir@test.com', 'Nehir', '1234')");
            stmt.execute("INSERT OR IGNORE INTO users (email, username, password_hash) VALUES ('asli@test.com', 'Aslı', '1234')");
            // Add Friend aramasını test etmek için henüz arkadaş olmayan kullanıcı
            stmt.execute("INSERT OR IGNORE INTO users (email, username, password_hash) VALUES ('zeynep@test.com', 'Zeynep', '1234')");

            String today = java.time.LocalDate.now().toString();
            String yesterday = java.time.LocalDate.now().minusDays(1).toString();
            String twoDaysAgo = java.time.LocalDate.now().minusDays(2).toString();

            // Arkadaşlıklar
            stmt.execute("INSERT OR IGNORE INTO friends VALUES ('elif@test.com', 'pelin@test.com', '" + today + "')");
            stmt.execute("INSERT OR IGNORE INTO friends VALUES ('elif@test.com', 'nehir@test.com', '" + today + "')");
            stmt.execute("INSERT OR IGNORE INTO friends VALUES ('elif@test.com', 'asli@test.com', '" + today + "')");

            // Rozetler
            stmt.execute("INSERT OR IGNORE INTO user_badges VALUES ('elif@test.com', '7 Day Streak')");
            stmt.execute("INSERT OR IGNORE INTO user_badges VALUES ('elif@test.com', '1 Month Streak')");

            // Leaderboard streak verileri
            stmt.execute("INSERT OR IGNORE INTO daily_records VALUES ('pelin@test.com', '" + today + "', 1)");
            stmt.execute("INSERT OR IGNORE INTO daily_records VALUES ('pelin@test.com', '" + yesterday + "', 1)");
            stmt.execute("INSERT OR IGNORE INTO daily_records VALUES ('pelin@test.com', '" + twoDaysAgo + "', 1)");
            stmt.execute("INSERT OR IGNORE INTO daily_records VALUES ('elif@test.com', '" + today + "', 1)");

            // Yorumlar
            String now = java.time.LocalDateTime.now().toString();
            stmt.execute("INSERT OR IGNORE INTO comments (id, profile_email, sender_email, message, created_at) " +
                    "VALUES (1, 'elif@test.com', 'pelin@test.com', 'I won''t let you take the lead today!', '" + now + "')");
            stmt.execute("INSERT OR IGNORE INTO comments (id, profile_email, sender_email, message, created_at) " +
                    "VALUES (2, 'elif@test.com', 'nehir@test.com', 'Congratulations on your new badge! 🎉', '" + now + "')");

        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("HydraBuddy - Profile Preview");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1000, 700);

            MainFrame panel;
            try {
                panel = new MainFrame();
            } catch (SQLException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }

            
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
