import database.*;
import ui.*;

public class Main {
    public static void main(String[] args) {
        DatabaseManager.initializeDatabase();
        MainFrame mymainFrame = new MainFrame();
        mymainFrame.setVisible(true);
    }
}
