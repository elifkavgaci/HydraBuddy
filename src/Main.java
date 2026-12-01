import database.DatabaseManager;
import javax.swing.SwingUtilities;
import ui.MainFrame;
import ui.Theme;

public class Main {
    public static void main(String[] args) {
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