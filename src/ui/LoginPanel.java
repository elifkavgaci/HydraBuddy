package ui;

import java.awt.*;
import javax.swing.*;

import model.User;
import database.*;

public class LoginPanel extends JPanel{
    private static final int DESIGN_WIDTH = 1000;
    private static final int DESIGN_HEIGHT = 670;
    
    private JTextField usernamefield;
    private JTextField passwordfield;
    private JButton enterbutton;
    private JButton createButton;
    private Image backgroundImage;
    private UserDAO userDAO = new UserDAO();

    public LoginPanel(MainFrame aThis){
        ImageIcon icon = new ImageIcon("src/ui/images/welcome.png");
        backgroundImage = icon.getImage();

        setLayout(null);
        setPreferredSize(new Dimension(DESIGN_WIDTH, DESIGN_HEIGHT));

        usernamefield = new PlaceHolderTextField("Username/Email");
        passwordfield = new PlaceHolderTextField("Password");
        enterbutton = new JButton("ENTER");
        createButton = new JButton("CREATE ACCOUNT");

        //details for the buttons
        enterbutton.setFont(new Font("Baloo Bhai",Font.BOLD, 15));
        enterbutton.setOpaque(true);
        enterbutton.setContentAreaFilled(true);
        enterbutton.setBorderPainted(false);
        enterbutton.setBackground(new Color(36,131,255));
        enterbutton.setForeground(Color.white);

        enterbutton.addActionListener(e -> {
            String loginInput = usernamefield.getText().trim();
            String password = passwordfield.getText().trim();

            if (loginInput.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields!");
                return;
            }


            User user = userDAO.loginUser(loginInput, password);
            if (user == null) {
                JOptionPane.showMessageDialog(this, "Invalid username/email or password!");
                return;
            }

            aThis.setCurrentUser(user);
            aThis.loadUserScreens();
            aThis.showScreen(MainFrame.DASHBOARD);
        });
        
        createButton.setFont(new Font("Baloo Bhai",Font.BOLD, 15));
        createButton.setOpaque(true);
        createButton.setContentAreaFilled(true);
        createButton.setBorderPainted(false);
        createButton.setBackground(new Color(2,112,191));
        createButton.setForeground(Color.white);
        createButton.addActionListener(e -> aThis.showScreen(MainFrame.REGISTER));

        this.add(usernamefield);
        this.add(passwordfield);
        this.add(enterbutton);
        this.add(createButton);

    }

    // layout the components based on the current size of the panel
    @Override
    public void doLayout() {
        setScaledBounds(usernamefield, 320, 292, 400, 45);
        setScaledBounds(passwordfield, 320, 350, 400, 45);
        setScaledBounds(enterbutton, 470, 420, 100, 45);
        setScaledBounds(createButton, 426, 480, 190, 55);
    }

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
        g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
    }

    
}

