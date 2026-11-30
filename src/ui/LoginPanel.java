package ui;

import java.awt.*;
import javax.swing.*;

public class LoginPanel extends JPanel{
    
    private JTextField usernamefield;
    private JTextField passwordfield;
    private JButton enterbutton;
    private JButton createButton;
    private Image backgroundImage;

    public LoginPanel(MainFrame aThis){
        ImageIcon icon = new ImageIcon("src/ui/images/welcome.png");
        backgroundImage = icon.getImage();

        setLayout(null);
        setPreferredSize(new Dimension(backgroundImage.getHeight(this),backgroundImage.getWidth(this)));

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

        //position of text fields and buttons
        int width = backgroundImage.getWidth(this);
        int heigth = backgroundImage.getHeight(this);
        usernamefield.setBounds(320, 292, 400, 57);
        passwordfield.setBounds(320,350, 400,57);
        enterbutton.setBounds(470,420,100,50);
        createButton.setBounds(426,480,190,70);
    }

    @Override
    protected void paintComponent(Graphics g){
        super.paintComponent(g);
        g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
    }

    
}

