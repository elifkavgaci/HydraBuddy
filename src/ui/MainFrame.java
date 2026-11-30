package ui;

import java.awt.*;
import javax.swing.*;
import model.User;

import database.*;


public class MainFrame extends JFrame {
    private static CardLayout cardLayout;
    private static JPanel mainPanel;
    private User currentUser;

    public static final String LOGIN = "LOGIN";
    public static final String REGISTER = "REGISTER";
    public static final String TEST = "TEST";
    public static final String DASHBOARD = "DASHBOARD";
    public static final String CALENDAR = "CALENDAR";
    public static final String SHOP = "SHOP";
    public static final String PROFILE = "PROFILE";
    public static final String LEADERBOARD = "LEADERBOARD";

    public MainFrame() {
        setTitle("HydraBuddy");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        LoginPanel myLogin = new LoginPanel(this);
        mainPanel.add(myLogin);
    
        CreateAccountPanel myCreateAccountPanel = new CreateAccountPanel();
        mainPanel.add(myCreateAccountPanel);

        TestPanel myTestPanel = new TestPanel();
        mainPanel.add(myTestPanel);

        HomePanel myHomePanel = new HomePanel(currentUser.getUsername(), new DatabaseManagerHome(DatabaseManager::getConnection));

        mainPanel.add(createPlaceholder("Dashboard Screen"), DASHBOARD);
        mainPanel.add(createPlaceholder("Calendar Screen"), CALENDAR);
        mainPanel.add(createPlaceholder("Shop Screen"), SHOP);
        mainPanel.add(createPlaceholder("Profile Screen"), PROFILE);
        mainPanel.add(createPlaceholder("Leaderboard Screen"), LEADERBOARD);

        add(mainPanel);
        showScreen(LOGIN);
    }

    private JPanel createPlaceholder(String text) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.add(new JLabel(text));
        return panel;
    }

    public static void showScreen(String screenName) {
        try {
            cardLayout.show(mainPanel, screenName);
        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }
}