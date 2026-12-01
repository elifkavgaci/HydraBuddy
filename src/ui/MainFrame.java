package ui;

import database.SocialDAO;
import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;
import model.User;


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

    private final ProfilePanel myProfile;

    public MainFrame() throws SQLException {
        setTitle("HydraBuddy");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        SocialDAO socialDAO = new SocialDAO();


        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // LoginPanel myLogin = new LoginPanel(this);
        // mainPanel.add(myLogin, LOGIN);
    
        // CreateAccountPanel myCreateAccountPanel = new CreateAccountPanel();
        // mainPanel.add(myCreateAccountPanel, REGISTER);

        // TestPanel myTestPanel = new TestPanel();
        // mainPanel.add(myTestPanel, TEST);

        // HomePanel myHomePanel = new HomePanel("nhr", new DatabaseManagerHome(DatabaseManager::getConnection));
        // mainPanel.add(myHomePanel, DASHBOARD);

        myProfile = new ProfilePanel(this, socialDAO);
        mainPanel.add(myProfile, PROFILE);

        ShopPanel myShopPanel = ShopPanel.createShopPanel(currentUser);
        mainPanel.add(myShopPanel, SHOP);

        //mainPanel.add(createPlaceholder("Calendar Screen"), CALENDAR);
        mainPanel.add(createPlaceholder("Shop Screen"), SHOP);
        mainPanel.add(createPlaceholder("Leaderboard Screen"), LEADERBOARD);

        setLayout(new BorderLayout());
        add(createSidebar(), BorderLayout.WEST);
        add(mainPanel, BorderLayout.CENTER);
        showScreen(LOGIN);
    }

    private JPanel createPlaceholder(String text) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.add(new JLabel(text));
        return panel;
    }

    public void showScreen(String screenName) {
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

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(Theme.CARD_WHITE);
        sidebar.setPreferredSize(new Dimension(Theme.SIDEBAR_WIDTH, 0));

        JButton homeBtn = new JButton("🏠");
        homeBtn.setFont(Theme.regular(26f));
        homeBtn.setMaximumSize(new Dimension(Theme.SIDEBAR_WIDTH, 62));
        homeBtn.setPreferredSize(new Dimension(Theme.SIDEBAR_WIDTH, 62));
        homeBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        homeBtn.setFocusPainted(false);
        homeBtn.setBorderPainted(false);
        homeBtn.setOpaque(true);
        homeBtn.setBackground(Theme.CARD_WHITE);

        JButton shopBtn = new JButton("🚪");
        shopBtn.setFont(Theme.regular(26f));
        shopBtn.setMaximumSize(new Dimension(Theme.SIDEBAR_WIDTH, 62));
        shopBtn.setPreferredSize(new Dimension(Theme.SIDEBAR_WIDTH, 62));
        shopBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        shopBtn.setFocusPainted(false);
        shopBtn.setBorderPainted(false);
        shopBtn.setOpaque(true);
        shopBtn.setBackground(Theme.CARD_WHITE);

        JButton profileBtn = new JButton("👤");
        profileBtn.setFont(Theme.regular(26f));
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
            this.showScreen(DASHBOARD);
        });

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
                myProfile.loadProfile("test@mail", "test2@mail");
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



