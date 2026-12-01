import database.*;
import java.sql.SQLException;
import ui.*;

public class Main {
    public static void main(String[] args) throws SQLException {
        DatabaseManager.initializeDatabase();
        
        MainFrame mymainFrame = new MainFrame();
        mymainFrame.setVisible(true);
    }
}
