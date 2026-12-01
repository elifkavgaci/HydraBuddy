import java.sql.SQLException;

import javax.swing.SwingUtilities;

import database.*;
import model.User;
import ui.*;

public class Main {
    public static void main(String[] args) throws SQLException {
        ;
        DatabaseManager.initializeDatabase();
        Theme.applyGlobalDefaults();

        SwingUtilities.invokeLater(() -> {
            try {
                MainFrame frame = new MainFrame();
                frame.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
}
