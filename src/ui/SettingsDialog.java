package ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import database.UserDAO;
import model.User;

import java.awt.*;
import java.sql.SQLException;

public class SettingsDialog extends JDialog {
    private static final Color GREEN_BTN = new Color(149, 201, 149);
    private static final Color PURPLE_BTN = new Color(155, 155, 255);
    private static final Color PINK_BTN = new Color(255, 155, 155);
    private static final Color CLOSE_RED = new Color(255, 95, 120);

    public SettingsDialog(MainFrame mainframe) {
        super(mainframe, "Settings", ModalityType.APPLICATION_MODAL);

        setUndecorated(true);
        setBackground(new Color(0, 0, 0, 0));

        RoundedPanel root = new RoundedPanel(24, Color.WHITE, true);
        root.setLayout(new BorderLayout(0, 14));
        root.setBorder(new EmptyBorder(18, 28, 26, 28));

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

        JLabel titleLabel = new JLabel("Settings");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        titleLabel.setBorder(new EmptyBorder(2, 16, 0, 0));

        topPanel.add(closeRow, BorderLayout.NORTH);
        topPanel.add(titleLabel, BorderLayout.CENTER);

        JPanel buttonsPanel = new JPanel();
        buttonsPanel.setLayout(new BoxLayout(buttonsPanel, BoxLayout.Y_AXIS));
        buttonsPanel.setOpaque(false);
        buttonsPanel.setBorder(new EmptyBorder(4, 4, 0, 4));

        RoundedButton retakeBtn = createSettingsButton("Take the test again", GREEN_BTN, 200);
        retakeBtn.addActionListener(e -> {
            mainframe.showScreen(MainFrame.TEST);
            dispose();

        });

        RoundedButton passwordBtn = createSettingsButton("Change Password", PURPLE_BTN, 190);
        passwordBtn.addActionListener(e -> {
            String newPassword = JOptionPane.showInputDialog(this, "Enter new password:");
            if (newPassword != null && !newPassword.trim().isEmpty()) {
                User currentUser = mainframe.getCurrentUser();
                try {
                    if (UserDAO.changePassword(currentUser.getEmail(), newPassword.trim())) {
                        currentUser.changePassword(UserDAO.hashPassword(newPassword.trim()));
                    }
                } catch (SQLException e1) {
                    e1.printStackTrace();
                }
                dispose();
            }
        });

        RoundedButton logoutBtn = createSettingsButton("Log Out", PINK_BTN, 115);
        logoutBtn.addActionListener(e -> {
            mainframe.showScreen(MainFrame.LOGIN);
            dispose();
        });

        buttonsPanel.add(retakeBtn);
        buttonsPanel.add(Box.createVerticalStrut(14));
        buttonsPanel.add(passwordBtn);
        buttonsPanel.add(Box.createVerticalStrut(14));
        buttonsPanel.add(logoutBtn);

        root.add(topPanel, BorderLayout.NORTH);
        root.add(buttonsPanel, BorderLayout.CENTER);

        setContentPane(root);
        setSize(330, 275);
        setLocationRelativeTo(mainframe);
    }

    private RoundedButton createSettingsButton(String text, Color color, int width) {
        RoundedButton btn = new RoundedButton(text, color, 10);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setPreferredSize(new Dimension(width, 40));
        btn.setMaximumSize(new Dimension(width, 40));
        return btn;
    }

}