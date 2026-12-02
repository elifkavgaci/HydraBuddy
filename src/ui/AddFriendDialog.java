package ui;

import database.SocialDAO;
import model.Friend;
import model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.List;
import java.util.function.Consumer;

/**
 * A dialog for adding friends to the user's friend list.
 * 
 */

public class AddFriendDialog extends JDialog {
    private static final Color PINK_BTN = new Color(255, 155, 155);
    private static final Color PURPLE_BTN = new Color(155, 155, 255);
    private static final Color CLOSE_RED = new Color(255, 95, 120);
    private static final String PLACEHOLDER = "Search by username or email...";

    private final SocialDAO socialDAO;
    private final String currentUserEmail;
    private final Runnable onFriendsChanged;
    private final Consumer<String> onViewProfile;

    private final JTextField searchField;
    private final JPanel searchResultsPanel;
    private final JPanel friendsListPanel;

    public AddFriendDialog(Window owner, SocialDAO socialDAO, String currentUserEmail,
                           Runnable onFriendsChanged, Consumer<String> onViewProfile) {
        super(owner, "Friends", ModalityType.APPLICATION_MODAL);
        this.socialDAO = socialDAO;
        this.currentUserEmail = currentUserEmail;
        this.onFriendsChanged = onFriendsChanged;
        this.onViewProfile = onViewProfile;

        setUndecorated(true);
        setBackground(new Color(0, 0, 0, 0));

        RoundedPanel root = new RoundedPanel(24, Color.WHITE, true);
        root.setLayout(new BorderLayout(0, 12));
        root.setBorder(new EmptyBorder(18, 24, 20, 24));

        JPanel topPanel = new JPanel(new BorderLayout(0, 8));
        topPanel.setOpaque(false);

        JPanel closeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        closeRow.setOpaque(false);
        closeRow.add(createCloseButton());

        JLabel titleLabel = new JLabel("Friends");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        titleLabel.setBorder(new EmptyBorder(2, 6, 0, 0));

        JPanel inputWrapper = new JPanel(new BorderLayout(8, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.setColor(Color.BLACK);
                g2.setStroke(new BasicStroke(1.2f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.dispose();
            }
        };
        inputWrapper.setOpaque(false);
        inputWrapper.setBorder(new EmptyBorder(7, 12, 7, 12));

        searchField = new JTextField(PLACEHOLDER);
        searchField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        searchField.setForeground(Color.GRAY);
        searchField.setBorder(null);
        searchField.setOpaque(false);

        searchField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (searchField.getText().equals(PLACEHOLDER)) {
                    searchField.setText("");
                    searchField.setForeground(Color.BLACK);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (searchField.getText().trim().isEmpty()) {
                    searchField.setText(PLACEHOLDER);
                    searchField.setForeground(Color.GRAY);
                }
            }
        });

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { updateSearchResults(); }
            public void removeUpdate(DocumentEvent e) { updateSearchResults(); }
            public void changedUpdate(DocumentEvent e) { updateSearchResults(); }
        });

        inputWrapper.add(searchField, BorderLayout.CENTER);
        inputWrapper.add(new JLabel("🔍"), BorderLayout.EAST);

        topPanel.add(closeRow, BorderLayout.NORTH);
        topPanel.add(titleLabel, BorderLayout.CENTER);
        topPanel.add(inputWrapper, BorderLayout.SOUTH);

        JPanel centerPanel = new JPanel(new GridLayout(2, 1, 0, 12));
        centerPanel.setOpaque(false);

        JPanel searchSection = new JPanel(new BorderLayout(0, 4));
        searchSection.setOpaque(false);
        JLabel searchTitle = new JLabel("Search Results");
        searchTitle.setFont(new Font("SansSerif", Font.BOLD, 13));
        searchTitle.setForeground(new Color(36, 56, 210));
        searchSection.add(searchTitle, BorderLayout.NORTH);

        searchResultsPanel = new JPanel();
        searchResultsPanel.setLayout(new BoxLayout(searchResultsPanel, BoxLayout.Y_AXIS));
        searchResultsPanel.setBackground(Color.WHITE);
        JScrollPane searchScroll = new JScrollPane(searchResultsPanel);
        searchScroll.setBorder(BorderFactory.createLineBorder(new Color(230, 230, 230)));
        searchSection.add(searchScroll, BorderLayout.CENTER);

        JPanel friendsSection = new JPanel(new BorderLayout(0, 4));
        friendsSection.setOpaque(false);
        JLabel friendsTitle = new JLabel("My Friends");
        friendsTitle.setFont(new Font("SansSerif", Font.BOLD, 13));
        friendsTitle.setForeground(new Color(36, 56, 210));
        friendsSection.add(friendsTitle, BorderLayout.NORTH);

        friendsListPanel = new JPanel();
        friendsListPanel.setLayout(new BoxLayout(friendsListPanel, BoxLayout.Y_AXIS));
        friendsListPanel.setBackground(Color.WHITE);
        JScrollPane friendsScroll = new JScrollPane(friendsListPanel);
        friendsScroll.setBorder(BorderFactory.createLineBorder(new Color(230, 230, 230)));
        friendsSection.add(friendsScroll, BorderLayout.CENTER);

        centerPanel.add(searchSection);
        centerPanel.add(friendsSection);

        root.add(topPanel, BorderLayout.NORTH);
        root.add(centerPanel, BorderLayout.CENTER);

        setContentPane(root);
        setSize(440, 480);
        setLocationRelativeTo(owner);

        updateSearchResults();
        refreshFriendsList();
    }

    private void updateSearchResults() {
        searchResultsPanel.removeAll();
        String query = searchField.getText().trim();

        if (query.isEmpty() || query.equals(PLACEHOLDER)) {
            addEmptyMessage(searchResultsPanel, "Type to find users...");
            return;
        }

        List<User> users = socialDAO.searchUsers(query, currentUserEmail);
        if (users.isEmpty()) {
            addEmptyMessage(searchResultsPanel, "No users found.");
            return;
        }

        for (User u : users) {
            JPanel row = createRow();
            JLabel nameLbl = new JLabel(u.getUsername() + " (" + u.getEmail() + ")");
            nameLbl.setFont(new Font("SansSerif", Font.PLAIN, 13));
            row.add(nameLbl, BorderLayout.CENTER);

            boolean isFriend = socialDAO.areFriends(currentUserEmail, u.getEmail());
            RoundedButton addBtn = new RoundedButton(isFriend ? "Added" : "Add", PURPLE_BTN, 10);
            addBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
            addBtn.setPreferredSize(new Dimension(72, 28));
            addBtn.setBorder(null);
            addBtn.setEnabled(!isFriend);

            addBtn.addActionListener(e -> {
                if (socialDAO.addFriend(currentUserEmail, u.getEmail())) {
                    updateSearchResults();
                    refreshFriendsList();
                    if (onFriendsChanged != null) onFriendsChanged.run();
                }
            });

            row.add(addBtn, BorderLayout.EAST);
            searchResultsPanel.add(row);
        }

        searchResultsPanel.revalidate();
        searchResultsPanel.repaint();
    }

    private void refreshFriendsList() {
        friendsListPanel.removeAll();
        List<Friend> friends = socialDAO.getFriends(currentUserEmail);

        if (friends.isEmpty()) {
            addEmptyMessage(friendsListPanel, "You have no friends yet.");
            return;
        }

        for (Friend f : friends) {
            JPanel row = createRow();
            JLabel nameLbl = new JLabel(f.getUsername());
            nameLbl.setFont(new Font("SansSerif", Font.BOLD, 13));
            row.add(nameLbl, BorderLayout.CENTER);

            JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
            actions.setOpaque(false);

            RoundedButton profileBtn = new RoundedButton("Profile", PURPLE_BTN, 10);
            profileBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
            profileBtn.setPreferredSize(new Dimension(68, 28));
            profileBtn.setBorder(null);
            profileBtn.addActionListener(e -> {
                dispose();
                if (onViewProfile != null) onViewProfile.accept(f.getUser().getEmail());
            });

            RoundedButton removeBtn = new RoundedButton("Remove", PINK_BTN, 10);
            removeBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
            removeBtn.setPreferredSize(new Dimension(74, 28));
            removeBtn.setBorder(null);
            removeBtn.addActionListener(e -> {
                if (socialDAO.removeFriend(currentUserEmail, f.getUser().getEmail())) {
                    refreshFriendsList();
                    updateSearchResults();
                    if (onFriendsChanged != null) onFriendsChanged.run();
                }
            });

            actions.add(profileBtn);
            actions.add(removeBtn);
            row.add(actions, BorderLayout.EAST);

            friendsListPanel.add(row);
        }

        friendsListPanel.revalidate();
        friendsListPanel.repaint();
    }

    private JPanel createRow() {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setBackground(Color.WHITE);
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(240, 240, 240)),
                new EmptyBorder(6, 8, 6, 8)
        ));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        return row;
    }

    private void addEmptyMessage(JPanel panel, String msg) {
        JLabel lbl = new JLabel(msg);
        lbl.setForeground(Color.GRAY);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lbl.setBorder(new EmptyBorder(8, 8, 8, 8));
        panel.add(lbl);
        panel.revalidate();
        panel.repaint();
    }

    private RoundedButton createCloseButton() {
        RoundedButton closeBtn = new RoundedButton("×", CLOSE_RED, 8);
        closeBtn.setForeground(Color.WHITE);
        closeBtn.setFont(new Font("SansSerif", Font.BOLD, 16));
        closeBtn.setPreferredSize(new Dimension(28, 28));
        closeBtn.setBorder(null);
        closeBtn.addActionListener(e -> dispose());
        return closeBtn;
    }
}