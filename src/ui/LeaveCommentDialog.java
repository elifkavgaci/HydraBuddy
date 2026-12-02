package ui;

import database.SocialDAO;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

public class LeaveCommentDialog extends JDialog {
    private static final Color PINK_BTN = new Color(255, 155, 155);
    private static final Color PURPLE_BTN = new Color(155, 155, 255);
    private static final Color CLOSE_RED = new Color(255, 95, 120);

    private final SocialDAO socialDAO;
    private final String viewerEmail;
    private final String profileOwnerEmail;
    private final Runnable onCommentAdded;
    private final String placeholder;
    private final JTextArea commentArea;

    public LeaveCommentDialog(Window owner, SocialDAO socialDAO, String viewerEmail, String profileOwnerEmail, String profileOwnerName, Runnable onCommentAdded) {
        super(owner, "Leave a Comment", ModalityType.APPLICATION_MODAL);
        this.socialDAO = socialDAO;
        this.viewerEmail = viewerEmail;
        this.profileOwnerEmail = profileOwnerEmail;
        this.onCommentAdded = onCommentAdded;
        this.placeholder = "Ex: Write a motivating message on " + profileOwnerName + "'s profile...";

        setUndecorated(true);
        setBackground(new Color(0, 0, 0, 0));

        RoundedPanel root = new RoundedPanel(24, Color.WHITE, true);
        root.setLayout(new BorderLayout(0, 12));
        root.setBorder(new EmptyBorder(18, 28, 24, 28));

        JPanel topPanel = new JPanel(new BorderLayout(0, 6));
        topPanel.setOpaque(false);

        JPanel closeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        closeRow.setOpaque(false);
        RoundedButton closeBtn = new RoundedButton("x", CLOSE_RED, 8);
        closeBtn.setForeground(Color.WHITE);
        closeBtn.setFont(new Font("SansSerif", Font.BOLD, 14));
        closeBtn.setPreferredSize(new Dimension(28, 28));
        closeBtn.setBorder(null);
        closeBtn.addActionListener(e -> dispose());
        closeRow.add(closeBtn);

        JLabel titleLabel = new JLabel("Leave a Comment");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        titleLabel.setBorder(new EmptyBorder(2, 14, 0, 0));

        topPanel.add(closeRow, BorderLayout.NORTH);
        topPanel.add(titleLabel, BorderLayout.CENTER);

        JPanel centerPanel = new JPanel(new BorderLayout(0, 10));
        centerPanel.setOpaque(false);

        // create a custom JPanel to wrap the JTextArea and provide a rounded border
        JPanel textWrapper = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.setColor(Color.BLACK);
                g2.setStroke(new BasicStroke(1.3f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.dispose();
            }
        };
        textWrapper.setOpaque(false);
        textWrapper.setBorder(new EmptyBorder(10, 14, 10, 14));

        commentArea = new JTextArea(placeholder, 3, 24);
        commentArea.setFont(new Font("SansSerif", Font.PLAIN, 15));
        commentArea.setForeground(Color.GRAY);
        commentArea.setLineWrap(true);
        commentArea.setWrapStyleWord(true);
        commentArea.setOpaque(false);
        commentArea.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (commentArea.getText().equals(placeholder)) {
                    commentArea.setText("");
                    commentArea.setForeground(Color.BLACK);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (commentArea.getText().trim().isEmpty()) {
                    commentArea.setText(placeholder);
                    commentArea.setForeground(Color.GRAY);
                }
            }
        });

        textWrapper.add(commentArea, BorderLayout.CENTER);

        // create a panel for the emoji buttons
        JPanel emojiPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 24, 0));
        emojiPanel.setOpaque(false);
        String[] emojis = {"💧", "👏", "🎉"};
        for (String emoji : emojis) {
            JButton emojiBtn = new JButton(emoji);
            emojiBtn.setFont(new Font("SansSerif", Font.PLAIN, 26));
            emojiBtn.setBorderPainted(false);
            emojiBtn.setContentAreaFilled(false);
            emojiBtn.setFocusPainted(false);
            emojiBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            emojiBtn.addActionListener(e -> insertEmoji(emoji));
            emojiPanel.add(emojiBtn);
        }

        centerPanel.add(textWrapper, BorderLayout.CENTER);
        centerPanel.add(emojiPanel, BorderLayout.SOUTH);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 36, 4));
        buttonPanel.setOpaque(false);

        RoundedButton cancelBtn = new RoundedButton("Cancel", PINK_BTN, 12);
        cancelBtn.setPreferredSize(new Dimension(115, 38));
        cancelBtn.addActionListener(e -> dispose());

        RoundedButton shareBtn = new RoundedButton("Share", PURPLE_BTN, 12);
        shareBtn.setPreferredSize(new Dimension(115, 38));
        shareBtn.addActionListener(e -> handleShare());

        buttonPanel.add(cancelBtn);
        buttonPanel.add(shareBtn);

        root.add(topPanel, BorderLayout.NORTH);
        root.add(centerPanel, BorderLayout.CENTER);
        root.add(buttonPanel, BorderLayout.SOUTH);

        setContentPane(root);
        setSize(410, 310);
        setLocationRelativeTo(owner);
    }

    // helper method to insert an emoji into the comment area
    private void insertEmoji(String emoji) {
        if (commentArea.getText().equals(placeholder)) {
            commentArea.setText("");
            commentArea.setForeground(Color.BLACK);
        }
        commentArea.append(emoji);
        commentArea.requestFocusInWindow();
    }

    // handle the share button click event
    private void handleShare() {
        String text = commentArea.getText().trim();
        if (text.isEmpty() || text.equals(placeholder)) {
            JOptionPane.showMessageDialog(this, "Please write a comment first.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (socialDAO.addComment(profileOwnerEmail, viewerEmail, text)) {
            if (onCommentAdded != null) {
                onCommentAdded.run();
            }
            dispose();
        }
    }
}