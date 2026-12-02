import database.*;
import java.sql.SQLException;
import javax.swing.SwingUtilities;
import ui.*;

public class Main {
    //initilaze the database, apply default fonts from theme and create main class for our app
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
