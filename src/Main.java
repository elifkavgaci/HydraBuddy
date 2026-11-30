import database.DatabaseManager;
<<<<<<< Updated upstream
=======
import database.DatabaseManagerHome;
import ui.MainFrame;
>>>>>>> Stashed changes
import javax.swing.SwingUtilities;
import ui.MainFrame;

public class Main {
    public static void main(String[] args) {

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