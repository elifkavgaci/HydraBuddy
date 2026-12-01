package ui;

import database.SocialDAO;
import database.SocialDAO.LeaderboardEntry;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import model.Comment;
import model.User;

public class ProfilePanel extends JPanel {
    private static final Color SKY_BLUE = new Color(135, 198, 238);
    private static final Color TITLE_BLUE = new Color(36, 56, 210);
    private static final Color RANK_GREEN = new Color(34, 139, 34);
    private static final Color BADGE_UNLOCKED = new Color(255, 244, 180);
    private static final Color BADGE_LOCKED = new Color(185, 185, 185);

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH.mm");

    private static final List<String> ALL_BADGES = Arrays.asList(
            "7 Day Streak", "1 Month Streak", "First Drop", "Hydro Hero",
            "Early Bird", "Social Butterfly", "Goal Crusher", "Hydra Master"
    );

    private final MainFrame mainFrame;
    private final SocialDAO socialDAO;

    private String viewerEmail;
    private String profileOwnerEmail;
    private String profileOwnerName = "User";

    private final JLabel usernameLabel;
    private final JButton addFriendBtn;
    private final JButton settingsBtn;
    private final JButton backToMyProfileBtn;
    private final JButton writeCommentBtn;

    private final JPanel badgesGrid;
    private final JPanel leaderboardList;
    private final JPanel commentsList;

    public ProfilePanel(MainFrame mainFrame, SocialDAO socialDAO) {
        this.mainFrame = mainFrame;
        this.socialDAO = socialDAO;

        setLayout(new BorderLayout());
        setBackground(SKY_BLUE);

        JPanel contentArea = new JPanel(new BorderLayout(0, 42));
        contentArea.setOpaque(false);
        contentArea.setBorder(new EmptyBorder(38, 76, 38, 76));

        RoundedPanel headerCard = new RoundedPanel(24, Color.WHITE);
        headerCard.setLayout(new BorderLayout());
        headerCard.setBorder(new EmptyBorder(14, 24, 14, 24));
        headerCard.setPreferredSize(new Dimension(0, 88));

        JPanel leftProfileInfo = new JPanel(new FlowLayout(FlowLayout.LEFT, 18, 4));
        leftProfileInfo.setOpaque(false);

        JPanel avatarCircle = createAvatarPlaceholder();

        usernameLabel = new JLabel("Username");
        usernameLabel.setFont(new Font("SansSerif", Font.BOLD, 19));

        backToMyProfileBtn = new JButton("← My Profile");
        backToMyProfileBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
        backToMyProfileBtn.setFocusPainted(false);
        backToMyProfileBtn.setVisible(false);
        backToMyProfileBtn.addActionListener(e -> loadProfile(viewerEmail, viewerEmail));

        leftProfileInfo.add(avatarCircle);
        leftProfileInfo.add(usernameLabel);
        leftProfileInfo.add(backToMyProfileBtn);

        JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 8));
        rightActions.setOpaque(false);

        addFriendBtn = createIconButton("👤+", "Friends", 24);
        addFriendBtn.addActionListener(e -> openAddFriendDialog());

        settingsBtn = createIconButton("⚙", "Settings", 26);
        settingsBtn.addActionListener(e -> openSettingsDialog());

        rightActions.add(addFriendBtn);
        rightActions.add(settingsBtn);

        headerCard.add(leftProfileInfo, BorderLayout.WEST);
        headerCard.add(rightActions, BorderLayout.EAST);
        contentArea.add(headerCard, BorderLayout.NORTH);

        JPanel middleRow = new JPanel(new GridLayout(1, 2, 64, 0));
        middleRow.setOpaque(false);

        RoundedPanel badgesCard = new RoundedPanel(24, Color.WHITE);
        badgesCard.setLayout(new BorderLayout(0, 12));
        badgesCard.setBorder(new EmptyBorder(16, 20, 18, 20));

        JLabel badgesTitle = new JLabel("Badges");
        badgesTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        badgesTitle.setForeground(TITLE_BLUE);
        badgesCard.add(badgesTitle, BorderLayout.NORTH);

        badgesGrid = new JPanel(new GridLayout(2, 4, 10, 10));
        badgesGrid.setOpaque(false);
        badgesGrid.setBorder(new EmptyBorder(4, 4, 4, 4));
        badgesCard.add(badgesGrid, BorderLayout.CENTER);

        RoundedPanel leaderboardCard = new RoundedPanel(24, Color.WHITE);
        leaderboardCard.setLayout(new BorderLayout(0, 12));
        leaderboardCard.setBorder(new EmptyBorder(16, 20, 18, 20));

        JLabel lbTitle = new JLabel("LeaderBoard");
        lbTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        lbTitle.setForeground(TITLE_BLUE);
        leaderboardCard.add(lbTitle, BorderLayout.NORTH);

        leaderboardList = new JPanel();
        leaderboardList.setLayout(new BoxLayout(leaderboardList, BoxLayout.Y_AXIS));
        leaderboardList.setOpaque(false);

        JScrollPane lbScroll = new JScrollPane(leaderboardList);
        lbScroll.setBorder(null);
        lbScroll.setOpaque(false);
        lbScroll.getViewport().setOpaque(false);
        leaderboardCard.add(lbScroll, BorderLayout.CENTER);

        middleRow.add(badgesCard);
        middleRow.add(leaderboardCard);
        contentArea.add(middleRow, BorderLayout.CENTER);

        RoundedPanel commentsCard = new RoundedPanel(24, Color.WHITE);
        commentsCard.setLayout(new BorderLayout(0, 10));
        commentsCard.setBorder(new EmptyBorder(14, 20, 16, 20));
        commentsCard.setPreferredSize(new Dimension(0, 195));

        JPanel commentsHeader = new JPanel(new BorderLayout());
        commentsHeader.setOpaque(false);

        JLabel commentsTitle = new JLabel("Comments");
        commentsTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        commentsTitle.setForeground(TITLE_BLUE);

        writeCommentBtn = createIconButton("📝", "Leave a Comment", 22);
        writeCommentBtn.addActionListener(e -> openLeaveCommentDialog());

        commentsHeader.add(commentsTitle, BorderLayout.WEST);
        commentsHeader.add(writeCommentBtn, BorderLayout.EAST);
        commentsCard.add(commentsHeader, BorderLayout.NORTH);

        commentsList = new JPanel();
        commentsList.setLayout(new BoxLayout(commentsList, BoxLayout.Y_AXIS));
        commentsList.setOpaque(false);

        JScrollPane commentsScroll = new JScrollPane(commentsList);
        commentsScroll.setBorder(null);
        commentsScroll.setOpaque(false);
        commentsScroll.getViewport().setOpaque(false);
        commentsCard.add(commentsScroll, BorderLayout.CENTER);

        contentArea.add(commentsCard, BorderLayout.SOUTH);
        add(contentArea, BorderLayout.CENTER);
    }
 
    // ?? why would you needn viewer email
    public void loadProfile(String viewerEmail, String profileOwnerEmail) {
        this.viewerEmail = viewerEmail;
        this.profileOwnerEmail = profileOwnerEmail;
        refresh();
    }

    public void refresh() {
        if (profileOwnerEmail == null || profileOwnerEmail.isEmpty()) return;

        User owner = socialDAO.getUserByEmail(profileOwnerEmail);
        if (owner == null) return;

        this.profileOwnerName = owner.getUsername();
        boolean isOwnProfile = viewerEmail != null && viewerEmail.equalsIgnoreCase(profileOwnerEmail);

        usernameLabel.setText(owner.getUsername());

        addFriendBtn.setVisible(isOwnProfile);
        settingsBtn.setVisible(isOwnProfile);
        backToMyProfileBtn.setVisible(!isOwnProfile);
        writeCommentBtn.setVisible(!isOwnProfile);

        loadBadges();
        loadLeaderboard();
        loadComments();
    }

    private void loadBadges() {
        badgesGrid.removeAll();
        Set<String> earned = new HashSet<>(socialDAO.getUserBadges(profileOwnerEmail));

        for (String badgeName : ALL_BADGES) {
            boolean unlocked = earned.contains(badgeName);
            badgesGrid.add(createBadgeItem(badgeName, unlocked));
        }

        badgesGrid.revalidate();
        badgesGrid.repaint();
    }

    private void loadLeaderboard() {
        leaderboardList.removeAll();
        List<LeaderboardEntry> entries = socialDAO.getLeaderboard(profileOwnerEmail);

        int rank = 1;
        for (LeaderboardEntry entry : entries) {
            JPanel row = new JPanel(new BorderLayout());
            row.setOpaque(false);
            row.setBorder(new EmptyBorder(6, 4, 6, 4));
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
            row.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
            left.setOpaque(false);

            JLabel rankLabel = new JLabel(String.valueOf(rank));
            rankLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
            rankLabel.setForeground(RANK_GREEN);

            JLabel nameLabel = new JLabel(entry.getUser().getUsername());
            nameLabel.setFont(new Font("SansSerif", Font.BOLD, 14));

            left.add(rankLabel);
            left.add(nameLabel);

            JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            right.setOpaque(false);

            JLabel streakLabel = new JLabel(entry.getStreak() + " Day Streak");
            streakLabel.setFont(new Font("SansSerif", Font.BOLD, 14));

            JLabel flameLabel = new JLabel("🔥");
            flameLabel.setFont(new Font("SansSerif", Font.PLAIN, 16));

            right.add(streakLabel);
            right.add(flameLabel);

            row.add(left, BorderLayout.WEST);
            row.add(right, BorderLayout.EAST);

            String targetEmail = entry.getUser().getEmail();
            row.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    loadProfile(viewerEmail, targetEmail);
                }
            });

            leaderboardList.add(row);
            rank++;
        }

        leaderboardList.revalidate();
        leaderboardList.repaint();
    }

    private void loadComments() {
        commentsList.removeAll();
        List<Comment> comments = socialDAO.getComments(profileOwnerEmail);

        if (comments.isEmpty()) {
            JLabel empty = new JLabel("No comments yet.");
            empty.setForeground(Color.GRAY);
            empty.setBorder(new EmptyBorder(10, 6, 10, 6));
            commentsList.add(empty);
        } else {
            for (Comment c : comments) {
                JPanel box = new JPanel(new BorderLayout(12, 0));
                box.setBackground(Color.WHITE);
                box.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Color.DARK_GRAY, 1),
                        new EmptyBorder(8, 12, 8, 12)
                ));
                box.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));

                JLabel textLabel = new JLabel("<html><b>" + c.getSender().getUsername() + ":</b> " + c.getMessage() + "</html>");
                textLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));

                JPanel rightMeta = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
                rightMeta.setOpaque(false);

                String dateStr = c.getTime().format(DATE_FMT);
                String timeStr = c.getTime().format(TIME_FMT);
                JLabel timeLabel = new JLabel("<html><div style='text-align:right;'>" + dateStr + "<br>" + timeStr + "</div></html>");
                timeLabel.setFont(new Font("SansSerif", Font.BOLD, 10));
                timeLabel.setForeground(Color.DARK_GRAY);
                rightMeta.add(timeLabel);

                if (viewerEmail != null && viewerEmail.equalsIgnoreCase(c.getSender().getEmail())) {
                    JButton deleteBtn = createIconButton("🗑", "Delete Comment", 16);
                    deleteBtn.addActionListener(e -> {
                        if (socialDAO.deleteComment(profileOwnerEmail, viewerEmail, c.getTime().toString())) {
                            loadComments();
                        }
                    });
                    rightMeta.add(deleteBtn);
                }

                box.add(textLabel, BorderLayout.CENTER);
                box.add(rightMeta, BorderLayout.EAST);

                commentsList.add(box);
                commentsList.add(Box.createVerticalStrut(8));
            }
        }

        commentsList.revalidate();
        commentsList.repaint();
    }

    private void openAddFriendDialog() {
        Window owner = SwingUtilities.getWindowAncestor(this);
        AddFriendDialog dialog = new AddFriendDialog(
                owner,
                socialDAO,
                viewerEmail,
                this::loadLeaderboard,
                friendEmail -> loadProfile(viewerEmail, friendEmail)
        );
        dialog.setVisible(true);
    }

    private void openLeaveCommentDialog() {
        Window owner = SwingUtilities.getWindowAncestor(this);
        LeaveCommentDialog dialog = new LeaveCommentDialog(
                owner, socialDAO, viewerEmail, profileOwnerEmail, profileOwnerName, this::loadComments
        );
        dialog.setVisible(true);
    }

    private void openSettingsDialog() {
        Window owner = SwingUtilities.getWindowAncestor(this);
        SettingsDialog dialog = new SettingsDialog(
                owner,
                () -> {
                    if (mainFrame != null) mainFrame.showScreen(MainFrame.TEST);
                },
                () -> JOptionPane.showMessageDialog(this, "Change Password screen coming soon!"),
                () -> {
                    if (mainFrame != null) {
                        mainFrame.setCurrentUser(null);
                        mainFrame.showScreen(MainFrame.LOGIN);
                    }
                }
        );
        dialog.setVisible(true);
    }

    // private JPanel createSidebar() {
    //     JPanel sidebar = new JPanel();
    //     sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
    //     sidebar.setBackground(Color.WHITE);
    //     sidebar.setPreferredSize(new Dimension(72, 0));

    //     JButton homeBtn = createSidebarButton("🏠", false);
    //     homeBtn.addActionListener(e -> {
    //         if (mainFrame != null) mainFrame.showScreen(MainFrame.DASHBOARD);
    //     });

    //     JButton shopBtn = createSidebarButton("🚪", false);
    //     shopBtn.addActionListener(e -> {
    //         if (mainFrame != null) mainFrame.showScreen(MainFrame.SHOP);
    //     });

    //     JButton profileBtn = createSidebarButton("👤", true);
    //     profileBtn.addActionListener(e -> loadProfile(viewerEmail, viewerEmail));

    //     sidebar.add(Box.createVerticalStrut(16));
    //     sidebar.add(homeBtn);
    //     sidebar.add(Box.createVerticalStrut(12));
    //     sidebar.add(shopBtn);
    //     sidebar.add(Box.createVerticalStrut(12));
    //     sidebar.add(profileBtn);
    //     sidebar.add(Box.createVerticalGlue());

    //     return sidebar;
    // }

    // private JButton createSidebarButton(String icon, boolean active) {
    //     JButton btn = new JButton(icon);
    //     btn.setFont(new Font("SansSerif", Font.PLAIN, 26));
    //     btn.setMaximumSize(new Dimension(72, 62));
    //     btn.setPreferredSize(new Dimension(72, 62));
    //     btn.setAlignmentX(Component.CENTER_ALIGNMENT);
    //     btn.setFocusPainted(false);
    //     btn.setBorderPainted(false);
    //     btn.setOpaque(true);
    //     btn.setBackground(active ? SKY_BLUE : Color.WHITE);
    //     btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    //     return btn;
    // }

    private JPanel createBadgeItem(String name, boolean unlocked) {
        JPanel item = new JPanel();
        item.setLayout(new BoxLayout(item, BoxLayout.Y_AXIS));
        item.setOpaque(false);

        JPanel circle = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(unlocked ? BADGE_UNLOCKED : BADGE_LOCKED);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        circle.setOpaque(false);
        Dimension circleSize = new Dimension(54, 54);
        circle.setPreferredSize(circleSize);
        circle.setMaximumSize(circleSize);
        circle.setMinimumSize(circleSize);
        circle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel iconLabel = new JLabel(unlocked ? "🏆" : "🔒");
        iconLabel.setFont(new Font("SansSerif", Font.PLAIN, 22));
        circle.add(iconLabel);

        JLabel nameLabel = new JLabel(unlocked ? "<html><center>" + name + "</center></html>" : " ", SwingConstants.CENTER);
        nameLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        nameLabel.setBorder(new EmptyBorder(6, 0, 0, 0));

        item.add(Box.createVerticalGlue());
        item.add(circle);
        item.add(nameLabel);
        item.add(Box.createVerticalGlue());
        return item;
    }

    private JPanel createAvatarPlaceholder() {
        JPanel avatar = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(225, 225, 225));
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        avatar.setOpaque(false);
        avatar.setPreferredSize(new Dimension(52, 52));
        JLabel emoji = new JLabel("🐹");
        emoji.setFont(new Font("SansSerif", Font.PLAIN, 28));
        avatar.add(emoji);
        return avatar;
    }

    private JButton createIconButton(String text, String tooltip, int fontSize) {
        JButton btn = new JButton(text);
        btn.setToolTipText(tooltip);
        btn.setFont(new Font("SansSerif", Font.PLAIN, fontSize));
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }


}