package database;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import javax.print.attribute.standard.MediaSize.Other;

import model.*;

public class DatabaseManagerHome {
    @FunctionalInterface
    public interface ConnectionFactory {
        Connection open() throws SQLException;
    }

    private final ConnectionFactory connections;

    public DatabaseManagerHome(ConnectionFactory connections) {
        this.connections = Objects.requireNonNull(connections);
    }

    public void addDrinkRecord(int userId, DrinkRecord record) throws SQLException {
        String ensureDay = """
            INSERT INTO daily_records (user_id, record_date) VALUES (?, ?)
            ON DUPLICATE KEY UPDATE record_date = record_date
            """;
        String insert = """
            INSERT INTO drink_records (user_id, record_date, beverage_name, amount_ml, recorded_at)
            VALUES (?, ?, ?, ?, ?)
            """;

        try (Connection connection = connections.open()) {
            connection.setAutoCommit(false);
            try (PreparedStatement day = connection.prepareStatement(ensureDay);
                 PreparedStatement drink = connection.prepareStatement(insert)) {
                Date date = Date.valueOf(record.getTime().toLocalDate());
                day.setInt(1, userId);
                day.setDate(2, date);
                day.executeUpdate();

                drink.setInt(1, userId);
                drink.setDate(2, date);
                drink.setString(3, record.getBeverage().getName());
                drink.setInt(4, record.getAmountMl());
                drink.setTimestamp(5, Timestamp.valueOf(record.getTime()));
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
    }

    public int getDailyTotalMl(int userId, LocalDate date, Beverage beverage) throws SQLException {
        String sql = """
            SELECT COALESCE(SUM(amount_ml), 0) FROM drink_records
            WHERE user_id = ? AND record_date = ? AND beverage_name = ?
            """;
        try (Connection connection = connections.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.setDate(2, Date.valueOf(date));
            statement.setString(3, beverage.getName());
            try (ResultSet rows = statement.executeQuery()) {
                rows.next();
                return rows.getInt(1);
            }
        }
    }

    public void saveDrinkGoal(int userId, DrinkGoal goal) throws SQLException {
        String sql = """
            INSERT INTO drink_goals (user_id, beverage_name, target_ml, is_limit)
            VALUES (?, ?, ?, ?)
            ON DUPLICATE KEY UPDATE target_ml = ?, is_limit = ?
            """;
        try (Connection connection = connections.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.setString(2, goal.getBeverage().getName());
            statement.setInt(3, goal.getTargetMl());
            statement.setBoolean(4, goal.getIsLimit());
            statement.setInt(5, goal.getTargetMl());
            statement.setBoolean(6, goal.getIsLimit());
            statement.executeUpdate();
        }
    }

    public List<DrinkGoal> getDrinkGoals(int userId) throws SQLException {
        String sql = """
            SELECT beverage_name, target_ml, is_limit FROM drink_goals
            WHERE user_id = ? ORDER BY beverage_name
            """;
        List<DrinkGoal> goals = new ArrayList<>();
        try (Connection connection = connections.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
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

    public int getWaterStreak(int userId, LocalDate today, int targetMl) throws SQLException {
        String sql = """
            SELECT record_date FROM drink_records
            WHERE user_id = ? AND beverage_name = 'Water' AND record_date <= ?
            GROUP BY record_date HAVING SUM(amount_ml) >= ?
            """;
        Set<LocalDate> completed = new HashSet<>();
        try (Connection connection = connections.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.setDate(2, Date.valueOf(today));
            statement.setInt(3, targetMl);
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    completed.add(rows.getDate("record_date").toLocalDate());
                }
            }
        }
        LocalDate day = completed.contains(today) ? today : today.minusDays(1);
        int streak = 0;
        while (completed.contains(day)) {
            streak++;
            day = day.minusDays(1);
        }
        return streak;
    }

    public Set<LocalDate> getCompletedWaterDays(
        String userEmail, LocalDate firstDayOfMonth, int targetMl)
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

        try (Connection connection = DatabaseManager.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, userEmail);
            statement.setString(2, firstDayOfMonth.toString());
            statement.setString(3, firstDayOfMonth.plusMonths(1).toString());
            statement.setInt(4, targetMl);

            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    completedDays.add(LocalDate.parse(rows.getString("record_date")));
                }
            }
        }

        return completedDays;
    }
}