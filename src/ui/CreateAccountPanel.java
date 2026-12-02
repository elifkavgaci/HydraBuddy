package ui;

import database.*;
import model.User;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.mail.MessagingException;
import javax.swing.*;

/**
 * A panel for creating a new user account.
 * CreateAccountPanel
 */

public class CreateAccountPanel extends JPanel {
    private static final int DESIGN_WIDTH = 1000;
    private static final int DESIGN_HEIGHT = 670;

    private JTextField emailField;
    private JTextField usernameField;
    private JTextField passwordField;
    private JTextField confirmPassworField;
    private JButton createButton;

    private JTextField codeVerify;
    private JButton verifyButton;

    private Image background;
    private ImageIcon createIcon;
    private ImageIcon verifyIcon;

    private JPanel createAccPanel;
    private JPanel verifyPanel;

    private final UserDAO userDAO = new UserDAO();
    private String expectedCode;
    private String pendingEmail;
    private String pendingUsername;
    private String pendingPassword;

    private final MainFrame mainFrame;

    public CreateAccountPanel(MainFrame mainFrame){

        this.mainFrame = mainFrame;
        //first assign the images
        createIcon = new ImageIcon("src/ui/images/createaccount.png");
        verifyIcon = new ImageIcon("src/ui/images/verify.png");

        this.setLayout(null);
        this.setPreferredSize(new Dimension(DESIGN_WIDTH, DESIGN_HEIGHT));
        createAccPanel = new JPanel(null);
        background = createIcon.getImage();
        createAccPanel.setOpaque(false);
        
        verifyPanel = new JPanel(null);
        verifyPanel.setOpaque(false);
        

        //save
        emailField = new PlaceHolderTextField("Email address");
        usernameField = new PlaceHolderTextField("Username");
        passwordField = new PlaceHolderTextField("Password");
        confirmPassworField = new PlaceHolderTextField("Password(Again)");
        createButton = new JButton("CREATE");

        createButton.setFont(new Font("Baloo Bhai",Font.BOLD, 15));
        createButton.setOpaque(true);
        createButton.setContentAreaFilled(true);
        createButton.setBorderPainted(false);
        createButton.setBackground(new Color(36,131,255));
        createButton.setForeground(Color.white);

        createAccPanel.add(emailField);
        createAccPanel.add(usernameField);
        createAccPanel.add(passwordField);
        createAccPanel.add(confirmPassworField);
        createAccPanel.add(createButton);


        //second screen: email verifying
        codeVerify = new PlaceHolderTextField("     __  __  __  __  __  __ ");
        verifyButton = new JButton("ENTER");

        verifyButton.setFont(new Font("Baloo Bhai",Font.BOLD, 19));
        verifyButton.setOpaque(true);
        verifyButton.setContentAreaFilled(true);
        verifyButton.setBorderPainted(false);
        verifyButton.setBackground(new Color(36,131,255));
        verifyButton.setForeground(Color.white);

        verifyPanel.add(codeVerify);
        verifyPanel.add(verifyButton);

        this.add(createAccPanel);
        this.add(verifyPanel);


        createAccPanel.setVisible(true);
        verifyPanel.setVisible(false);

        //add action listeners for the buttons
        createButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String email = emailField.getText().trim();
                String username = usernameField.getText().trim();
                String password = passwordField.getText().trim();
                String password_again = confirmPassworField.getText().trim();

                if(email.isBlank() || username.isBlank() || password.isBlank()|| password_again.isBlank()){
                    JOptionPane.showMessageDialog(CreateAccountPanel.this, "Please fill all the fields!");
                    return;
                }

                if(!password.equals(password_again)){
                    JOptionPane.showMessageDialog(CreateAccountPanel.this, "Passwords dont match!");
                    return;
                }

                if (userDAO.isUserExists(email, username)) {
                    JOptionPane.showMessageDialog(CreateAccountPanel.this, "This email or username is already in use!");
                    return;
                }

                expectedCode = EmailService.generateCode();
                pendingEmail = email;
                pendingUsername = username;
                pendingPassword = password;

                try {
                    EmailService.sendVerificationCode(email, expectedCode);
                } catch (MessagingException e1) {
                    e1.printStackTrace();
                }

                createAccPanel.setVisible(false);
                verifyPanel.setVisible(true);
                background = verifyIcon.getImage();
                repaint();

            }
        });

        verifyButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
               String code = codeVerify.getText().trim();
                if (expectedCode == null || !code.equals(expectedCode)) {
                    JOptionPane.showMessageDialog(CreateAccountPanel.this, "Incorrect code!");
                    return;
                }

                if (userDAO.registerUser(pendingEmail, pendingUsername, pendingPassword)) {
                    User newUser = userDAO.loginUser(pendingEmail, pendingPassword);
                    mainFrame.setCurrentUser(newUser);
                    mainFrame.showScreen(MainFrame.TEST);
                    resetPanel();
                }
               //mainFrame.showPanel(test)
            }
        });


    }

    // layout the components based on the current size of the panel
    @Override
    public void doLayout() {
        createAccPanel.setBounds(0, 0, getWidth(), getHeight());
        verifyPanel.setBounds(0, 0, getWidth(), getHeight());

        setScaledBounds(emailField, 380, 185, 550, 45);
        setScaledBounds(usernameField, 380, 270, 550, 45);
        setScaledBounds(passwordField, 380, 360, 550, 45);
        setScaledBounds(confirmPassworField, 380, 456, 550, 45);
        setScaledBounds(createButton, 739, 524, 124, 45);
        setScaledBounds(codeVerify, 500, 320, 360, 75);
        setScaledBounds(verifyButton, 610, 410, 150, 55);
    }

    // helper method to set the bounds of a component based on the current size of the panel
    private void setScaledBounds(Component component, int x, int y, int width, int height) {
        double scaleX = getWidth() / (double) DESIGN_WIDTH;
        double scaleY = getHeight() / (double) DESIGN_HEIGHT;
        component.setBounds(
                (int) Math.round(x * scaleX),
                (int) Math.round(y * scaleY),
                (int) Math.round(width * scaleX),
                (int) Math.round(height * scaleY)
        );
    }

    @Override
    protected void paintComponent(Graphics g){
        super.paintComponent(g);
        g.drawImage(background, 0, 0, getWidth(), getHeight(), this);
    }

    private void resetPanel() {
        emailField.setText("");
        usernameField.setText("");
        passwordField.setText("");
        confirmPassworField.setText("");
        codeVerify.setText("");

        expectedCode = null;
        pendingEmail = null;
        pendingUsername = null;
        pendingPassword = null;

        verifyPanel.setVisible(false);
        createAccPanel.setVisible(true);
        background = createIcon.getImage();
        repaint();
    }
}
