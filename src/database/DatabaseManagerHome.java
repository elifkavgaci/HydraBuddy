package database;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import model.*;

//handles database operations for the home panel
public class DatabaseManagerHome {
    //provides a connection when a database operation needs one
    @FunctionalInterface
    public interface ConnectionFactory {
        Connection open() throws SQLException;
    }
    private final ConnectionFactory connections;

    public DatabaseManagerHome(ConnectionFactory connections) {
        this.connections = Objects.requireNonNull(connections);
    }


    //saves one drink entry and checks rewards if the drink is water
    public void addDrinkRecord(String username, DrinkRecord record) throws SQLException {
        String ensureDay = """
            INSERT INTO daily_records (user_email, record_date) VALUES (?, ?)
            ON CONFLICT(user_email, record_date) DO NOTHING
            """;
        String insert = """
            INSERT INTO drink_records (user_email, record_date, beverage_name, amount_ml, record_time)
            VALUES (?, ?, ?, ?, ?)
            """;
        String email = null;

        try (Connection connection =connections.open()) {
            //save the daily row and the drink entry in the same transaction
            connection.setAutoCommit(false);

            try (PreparedStatement day = connection.prepareStatement(ensureDay);
                 PreparedStatement drink = connection.prepareStatement(insert)) {
                email = findEmail(connection, username);
                String date = record.getTime().toLocalDate().toString();
                day.setString(1, email);
                day.setString(2, date);
                //create the daily row only if it does not already exist
                day.executeUpdate();

                drink.setString(1, email);
                drink.setString(2, date);
                drink.setString(3, record.getBeverage().getName());
                drink.setInt(4, record.getAmountMl());
                drink.setString(5, record.getTime().toString());
                drink.executeUpdate();
                connection.commit();
            } catch (SQLException failure) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackFailure) {
                    failure.addSuppressed(rollbackFailure);
                }
                throw failure;
            }
        }
        //check rewards after the drink entry has been committed
        if (record.getBeverage().getName().equals("Water")) {
            checkWaterRewards(username, email, record);
        }
    }


    //returns the total amount of one beverage on the requested date
    public int getDailyTotalMl(String username, LocalDate date, Beverage beverage) throws SQLException {
        String sql = """
            SELECT COALESCE(SUM(amount_ml), 0) FROM drink_records
            WHERE user_email = ? AND record_date = ? AND beverage_name = ?
            """;
        try (Connection connection =connections.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, findEmail(connection, username));

            statement.setString(2, date.toString());
            statement.setString(3, beverage.getName());

            try (ResultSet rows = statement.executeQuery()) {
                
                rows.next();
                return rows.getInt(1);
            }
        }
    }

    //inserts a goal or updates the existing goal for the same beverage
    public void saveDrinkGoal(String username, DrinkGoal goal) throws SQLException {
        String sql = """
            INSERT INTO drink_goals (user_email, beverage_name, target_ml, is_limit)
            VALUES (?, ?, ?, ?)
            ON CONFLICT(user_email, beverage_name) DO UPDATE SET
                target_ml = excluded.target_ml, is_limit = excluded.is_limit
            """;
        try (Connection connection = connections.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, findEmail(connection, username));
            statement.setString(2, goal.getBeverage().getName());
            statement.setInt(3, goal.getTargetMl());
            statement.setBoolean(4, goal.getIsLimit());
            statement.executeUpdate();
        }
    }

    //reads saved goals and converts the rows into DrinkGoal objects
    public List<DrinkGoal> getDrinkGoals(String username) throws SQLException {
        String sql = """
            SELECT beverage_name, target_ml, is_limit FROM drink_goals
            WHERE user_email = ? ORDER BY beverage_name
            """;
        List<DrinkGoal> goals = new ArrayList<>();
        try (Connection connection = connections.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, findEmail(connection, username));
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    Beverage beverage = switch (rows.getString("beverage_name")) {
                        case "Water" -> new Water();
                        case "Coffee" -> new Coffee();
                        case "Tea" -> new Tea();
                        default -> new Other(rows.getString("beverage_name"), "");
                    };
                    goals.add(new DrinkGoal(beverage, rows.getInt("target_ml"),
                            rows.getBoolean("is_limit")));
                }
            }
        }
        return goals;
    }

    //counts consecutive days on which the user reached the water goal
    public int getWaterStreak(String username, LocalDate today, int targetMl) throws SQLException {
        String sql = """
            SELECT record_date FROM drink_records
            WHERE user_email = ? AND beverage_name = 'Water' AND record_date <= ?
            GROUP BY record_date HAVING SUM(amount_ml) >= ?
            """;
        Set<LocalDate> completed = new HashSet<>();
        try (Connection connection = connections.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, findEmail(connection, username));
            statement.setString(2, today.toString());
            statement.setInt(3, targetMl);
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    completed.add(LocalDate.parse(rows.getString("record_date")));
                }
            }
        }
        //start from yesterday if today's goal is still incomplete
        LocalDate day = completed.contains(today) ? today : today.minusDays(1);
        int streak = 0;
        while (completed.contains(day)) {
            streak++;
            day = day.minusDays(1);
        }
        return streak;
    }

    //returns the completed water-goal dates for the calendar month
    public Set<LocalDate> getCompletedWaterDays(
        String username, LocalDate firstDayOfMonth, int targetMl)
        throws SQLException {

        String sql = """
            SELECT record_date
            FROM drink_records
            WHERE user_email = ?
            AND beverage_name = 'Water'
            AND record_date >= ?
            AND record_date < ?
            GROUP BY record_date
            HAVING SUM(amount_ml) >= ?
            """;

        Set<LocalDate> completedDays = new HashSet<>();

        try (Connection connection = connections.open();
            PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, findEmail(connection, username));
            statement.setString(2, firstDayOfMonth.toString());
            statement.setString(3, firstDayOfMonth.plusMonths(1).toString());
            statement.setInt(4, targetMl);

            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    completedDays.add(
                        LocalDate.parse(rows.getString("record_date"))
                    );
                }
            }
        }

        return completedDays;
    }
    //looks up the email used to identify the user's records in the database
    private String findEmail(Connection connection, String username) throws SQLException {
        String sql = "SELECT email FROM users WHERE username = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            try (ResultSet rows = statement.executeQuery()) {
                if (!rows.next()) {
                    throw new SQLException("Username not found: " + username);
                }
                return rows.getString("email");
            }
        }
    }
    
    //uses the daily water total and streak to check for coins and badges
    private void checkWaterRewards(String username, String email, DrinkRecord record) throws SQLException {
        LocalDate today = record.getTime().toLocalDate();

        int targetMl = 2000;
        for (DrinkGoal g : getDrinkGoals(username)) {
            if (g.getBeverage().getName().equals("Water")) {
                targetMl = g.getTargetMl();
                break;
            }
        }

        int dailyTotal = getDailyTotalMl(username, today, record.getBeverage());
        int streak = getWaterStreak(username, today, targetMl);

        DatabaseManager.giveBadge(email, "First Drop");

        if (record.getTime().getHour() < 9) {
            DatabaseManager.giveBadge(email, "Early Bird");
        }

        if (dailyTotal >= targetMl) {
            if (markGoalCompleted(email, today.toString())) {
                DatabaseManager.giveCoin(email, 50);
            }
            DatabaseManager.giveBadge(email, "Goal Crusher");
        }

        if (streak >= 7)  DatabaseManager.giveBadge(email, "7 Day Streak");
        if (streak >= 30) DatabaseManager.giveBadge(email, "1 Month Streak");
    }

    //returns true only when the daily row changes from incomplete to complete
    private boolean markGoalCompleted(String email, String date) throws SQLException {
        String sql = "UPDATE daily_records SET goal_completed = 1 WHERE user_email = ? AND record_date = ? AND goal_completed = 0";
        try (Connection conn = connections.open();
            PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, date);
            return ps.executeUpdate() > 0;
        }
    }
}