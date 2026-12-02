package ui;

import database.DatabaseManager;
import database.DatabaseManagerHome;
import database.SocialDAO;
import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;
import model.User;


public class MainFrame extends JFrame {
    private static CardLayout cardLayout;
    private static JPanel mainPanel;
    private User currentUser;
    private HomePanel myHomePanel;
    private ShopPanel myShopPanel;
    public static final String LOGIN = "LOGIN";
    public static final String REGISTER = "REGISTER";
    public static final String TEST = "TEST";
    public static final String DASHBOARD = "DASHBOARD";
    public static final String CALENDAR = "CALENDAR";
    public static final String SHOP = "SHOP";
    public static final String PROFILE = "PROFILE";
    public static final String LEADERBOARD = "LEADERBOARD";
    private final ProfilePanel myProfile;
    private JPanel sidebar;

    //constructor
    public MainFrame() throws SQLException {
        setTitle("HydraBuddy");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        SocialDAO socialDAO = new SocialDAO();
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        LoginPanel myLogin = new LoginPanel(this);
        mainPanel.add(myLogin, LOGIN);
        CreateAccountPanel myCreateAccountPanel = new CreateAccountPanel(this);
        mainPanel.add(myCreateAccountPanel, REGISTER);
        TestPanel myTestPanel = new TestPanel(this);
        mainPanel.add(myTestPanel, TEST);
        myProfile = new ProfilePanel(this, socialDAO);
        mainPanel.add(myProfile, PROFILE);
        setLayout(new BorderLayout());
        sidebar = createSidebar();
        add(sidebar, BorderLayout.WEST);
        add(mainPanel, BorderLayout.CENTER);
        showScreen(LOGIN);
    }

    //sets the sidebar visible according to which page you are in
    public void showScreen(String screenName) {
        cardLayout.show(mainPanel, screenName);
        if (screenName.equals(LOGIN) || screenName.equals(REGISTER) || screenName.equals(TEST)) {
            sidebar.setVisible(false);
        } else {
            sidebar.setVisible(true);
        }
        revalidate();
        repaint();
    }

    // getters and setters for currentUser
    public User getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    //loads the screen of the user who have logged in their account
    public void loadUserScreens() {
        if (currentUser == null) return;
        try {
            myHomePanel = new HomePanel(currentUser.getUsername(), new DatabaseManagerHome(DatabaseManager::getConnection));
            mainPanel.add(myHomePanel, DASHBOARD);
            myShopPanel = ShopPanel.createShopPanel(currentUser);
            mainPanel.add(myShopPanel, SHOP);
            myHomePanel.updateAvatarFromShop(myShopPanel);

        } catch (Exception e) {

            System.err.println("HomePanel error:");
            e.printStackTrace();
        }

        try {
            myProfile.loadProfile(currentUser.getEmail(), currentUser.getEmail());
        } catch (Exception e) {
            System.err.println("ProfilePanel error:");
            e.printStackTrace();
        }
    }

    // creates the sidebar with navigation buttons
    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(Theme.CARD_WHITE);
        sidebar.setPreferredSize(new Dimension(Theme.SIDEBAR_WIDTH, 0));


        JButton homeBtn = new JButton("🏠");
        homeBtn.setFont(new Font("SansSerif", Font.PLAIN, 24));
        homeBtn.setMaximumSize(new Dimension(Theme.SIDEBAR_WIDTH, 62));
        homeBtn.setPreferredSize(new Dimension(Theme.SIDEBAR_WIDTH, 62));
        homeBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        homeBtn.setFocusPainted(false);
        homeBtn.setBorderPainted(false);
        homeBtn.setOpaque(true);
        homeBtn.setBackground(Theme.CARD_WHITE);

        JButton shopBtn = new JButton("🚪");
        shopBtn.setFont(new Font("SansSerif", Font.PLAIN, 24));
        shopBtn.setMaximumSize(new Dimension(Theme.SIDEBAR_WIDTH, 62));
        shopBtn.setPreferredSize(new Dimension(Theme.SIDEBAR_WIDTH, 62));
        shopBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        shopBtn.setFocusPainted(false);
        shopBtn.setBorderPainted(false);
        shopBtn.setOpaque(true);
        shopBtn.setBackground(Theme.CARD_WHITE);

        JButton profileBtn = new JButton("👤");
        profileBtn.setFont(new Font("SansSerif", Font.PLAIN, 24));
        profileBtn.setMaximumSize(new Dimension(Theme.SIDEBAR_WIDTH, 62));
        profileBtn.setPreferredSize(new Dimension(Theme.SIDEBAR_WIDTH, 62));
        profileBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        profileBtn.setFocusPainted(false);
        profileBtn.setBorderPainted(false);
        profileBtn.setOpaque(true);
        profileBtn.setBackground(Theme.CARD_WHITE);
        profileBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        homeBtn.addActionListener(e -> {
            homeBtn.setBackground(Theme.SKY_BLUE);
            shopBtn.setBackground(Theme.CARD_WHITE);
            profileBtn.setBackground(Theme.CARD_WHITE);
            if (myHomePanel != null && myShopPanel != null) {
                myHomePanel.updateAvatarFromShop(myShopPanel);
            }
            this.showScreen(DASHBOARD);
        });

        //Action listeners

        shopBtn.addActionListener(e -> {
            homeBtn.setBackground(Theme.CARD_WHITE);
            shopBtn.setBackground(Theme.SKY_BLUE);
            profileBtn.setBackground(Theme.CARD_WHITE);
            this.showScreen(SHOP);
        });

        profileBtn.addActionListener(e -> {
            homeBtn.setBackground(Theme.CARD_WHITE);
            shopBtn.setBackground(Theme.CARD_WHITE);
            profileBtn.setBackground(Theme.SKY_BLUE);
            if(currentUser != null){
                myProfile.loadProfile(currentUser.getEmail(), currentUser.getEmail());
            }
            this.showScreen(PROFILE);
        });

        sidebar.add(Box.createVerticalStrut(16));
        sidebar.add(homeBtn);
        sidebar.add(Box.createVerticalStrut(12));
        sidebar.add(shopBtn);
        sidebar.add(Box.createVerticalStrut(12));
        sidebar.add(profileBtn);
        sidebar.add(Box.createVerticalGlue());

        return sidebar;
    }
}



