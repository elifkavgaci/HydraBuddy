<<<<<<< Updated upstream
import database.DatabaseManager;
import javax.swing.SwingUtilities;
import ui.MainFrame;
import ui.Theme;
=======
import java.sql.SQLException;

import database.*;
import model.User;
import ui.*;
>>>>>>> Stashed changes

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
<<<<<<< Updated upstream
}
=======


}
>>>>>>> Stashed changes
