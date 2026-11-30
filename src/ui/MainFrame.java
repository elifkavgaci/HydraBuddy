import database.DatabaseManager;
import database.DatabaseManagerHome;
import ui.MainFrame;
import javax.swing.SwingUtilities;

<<<<<<< Updated upstream
import java.awt.*;
import javax.swing.*;
import model.User;
=======
public class Main {
    public static void main(String[] args) {
>>>>>>> Stashed changes

        DatabaseManager.initializeDatabase();

        SwingUtilities.invokeLater(() -> {

            DatabaseManagerHome databaseManagerHome =
                new DatabaseManagerHome();

            MainFrame frame = new MainFrame();

            frame.openDashboard(1, databaseManagerHome);

            frame.setVisible(true);
        });
    }
}