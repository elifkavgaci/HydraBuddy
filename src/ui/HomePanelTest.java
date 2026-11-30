package ui;

import javax.swing.*;
import database.DatabaseManager;
import database.DatabaseManagerHome;

public class HomePanelTest {

    public static void main(String[] args) {

        DatabaseManager.initializeDatabase();

        SwingUtilities.invokeLater(() -> {

            DatabaseManagerHome databaseManagerHome =
                new DatabaseManagerHome();

            JFrame frame = new JFrame("HomePanel Test");

            HomePanel homePanel =
                new HomePanel(1, databaseManagerHome);

            frame.add(homePanel);
            frame.setSize(1000, 700);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}