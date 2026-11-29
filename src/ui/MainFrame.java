package ui;

import java.awt.*;
import javax.swing.*;
import model.User;

public class MainFrame extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainPanel;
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

        mainPanel.add(createPlaceholder("Login Screen"), LOGIN);
        mainPanel.add(createPlaceholder("Register Screen"), REGISTER);
        mainPanel.add(createPlaceholder("Onboarding Test Screen"), TEST);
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

    public void showScreen(String screenName) {
        cardLayout.show(mainPanel, screenName);
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }
}