package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
//database for the attributes on shop panel

public class ShopDAO {
    //almost all of the methods on this class just uses database to get users information.
    
    //search by columns on database
    public ArrayList<String> getOwnedItems(String userEmail) throws SQLException {
        ArrayList<String> ownedItems = new ArrayList<>();
        String sql = "SELECT item_name FROM user_items WHERE user_email = ?";

        Connection conn = DatabaseManager.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, userEmail);
        ResultSet rs = stmt.executeQuery();

        while (rs.next()) {
            ownedItems.add(rs.getString("item_name"));
        }

        rs.close();
        stmt.close();
        conn.close();
        return ownedItems;
    }


    public boolean purchaseItem(String userEmail, String itemName, String itemType, int price) throws SQLException {
        String deductCoinsSql = "UPDATE users SET coins = coins - ? WHERE email = ? AND coins >= ?";
        String insertItemSql = "INSERT OR IGNORE INTO user_items (user_email, item_name, item_type, is_equipped) VALUES (?, ?, ?, 0)";

        Connection conn = DatabaseManager.getConnection();
        conn.setAutoCommit(false);

        PreparedStatement deductStmt = conn.prepareStatement(deductCoinsSql);
        deductStmt.setInt(1, price);
        deductStmt.setString(2, userEmail);
        deductStmt.setInt(3, price);
        int rowsUpdated = deductStmt.executeUpdate();
        deductStmt.close();

        if (rowsUpdated == 0) {
            conn.rollback();
            conn.setAutoCommit(true);
            conn.close();
            return false;
        }

        PreparedStatement insertStmt = conn.prepareStatement(insertItemSql);
        insertStmt.setString(1, userEmail);
        insertStmt.setString(2, itemName);
        insertStmt.setString(3, itemType);
        insertStmt.executeUpdate();
        insertStmt.close();

        conn.commit();
        conn.setAutoCommit(true);
        conn.close();
        return true;
    }

    public void updateSelectedAvatar(String userEmail, String avatarName) throws SQLException {
        String sql = "UPDATE users SET selected_avatar = ? WHERE email = ?";

        Connection conn = DatabaseManager.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, avatarName);
        stmt.setString(2, userEmail);
        stmt.executeUpdate();

        stmt.close();
        conn.close();
    }

    public String getSelectedAvatar(String userEmail) throws SQLException {
        String sql =  "SELECT selected_avatar FROM users where email = ?";

        Connection conn = DatabaseManager.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, userEmail);
        ResultSet rs = stmt.executeQuery();

        String avatar = null;
        if (rs.next()) {
            avatar = rs.getString("selected_avatar");
        }

        rs.close();
        stmt.close();
        conn.close();
        return avatar;
    }

    public void setEquippedItem(String userEmail, String itemType, String itemName) throws SQLException {
        String unequipAllSql = "UPDATE user_items SET is_equipped = 0 WHERE user_email = ? AND item_type = ?";
        String equipOneSql = "UPDATE user_items SET is_equipped = 1 WHERE user_email = ? AND item_name = ?";

        Connection conn = DatabaseManager.getConnection();
        conn.setAutoCommit(false);

        PreparedStatement unequipStmt = conn.prepareStatement(unequipAllSql);
        unequipStmt.setString(1, userEmail);
        unequipStmt.setString(2, itemType);
        unequipStmt.executeUpdate();
        unequipStmt.close();

        if (itemName != null) {
            PreparedStatement equipStmt = conn.prepareStatement(equipOneSql);
            equipStmt.setString(1, userEmail);
            equipStmt.setString(2, itemName);
            equipStmt.executeUpdate();
            equipStmt.close();
        }

        conn.commit();
        conn.setAutoCommit(true);
        conn.close();
    }

    public ArrayList<String> getEquippedItems(String userEmail) throws SQLException {
        ArrayList<String> equipped = new ArrayList<>();
        String sql = "SELECT item_name FROM user_items WHERE user_email = ? AND is_equipped = 1";

        Connection conn = DatabaseManager.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, userEmail);
        ResultSet rs = stmt.executeQuery();

        while (rs.next()) {
            equipped.add(rs.getString("item_name"));
        }

        rs.close();
        stmt.close();
        conn.close();
        return equipped;
    } 

    public int getUserBalance(String userEmail) throws SQLException {
        String sql = "SELECT coins FROM users WHERE email = ?";

        Connection conn = DatabaseManager.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, userEmail);
        ResultSet rs = stmt.executeQuery();


        int balance = 0;
        if (rs.next()) balance = rs.getInt("coins");

        rs.close();
        stmt.close();
        conn.close();
        return balance;
    }

    public void updateBalance(String userEmail, int balanceUpdated) throws SQLException {
        String sql = "UPDATE users SET coins = ? WHERE email = ?";

        Connection conn = DatabaseManager.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, balanceUpdated);
        stmt.setString(2, userEmail);
        stmt.executeUpdate();

        stmt.close();
        conn.close();
    }

}
