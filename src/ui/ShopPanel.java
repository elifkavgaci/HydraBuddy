package ui;
import database.ShopDAO;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.sql.SQLException;
import java.util.ArrayList;
import javax.swing.*;
import model.Accessory;
import model.Avatar;
import model.Coin;
import model.Item;
import model.User;

public class ShopPanel extends JPanel {
    
    private static final Color BG_BLUE = new Color(162, 190, 224);
    private Coin coins = new Coin(20);
    private Avatar activeAvatar;
    private Accessory equippedHead;
    private Accessory equippedLower;
    private CharacterCanvas characterCanvas;
    private ImageIcon coinIcon;
    private JLabel balanceLabel;
    private final String userEmail;
    private final ShopDAO shopDAO = new ShopDAO();
    private MainFrame mainFrame;
    private final ImageIcon backgroundImage = new ImageIcon(ShopPanel.class.getResource("/ui/images/background2.jpg"));

    public ShopPanel(String userEmail, Coin coins, Avatar initialAvatar, ArrayList<Accessory> headAccessories, ArrayList<Accessory> lowerAccessories, ArrayList<Avatar> avatars){
        this.userEmail = userEmail;
        this.coins = coins;
        this.activeAvatar = initialAvatar;


        coinIcon = loadScaledIcon("src/ui/images/coin.png", 26, 26);

        setLayout(new BorderLayout());
        setBackground(BG_BLUE);

        add(buildTopbar(), BorderLayout.NORTH);
        characterCanvas = new CharacterCanvas();
        add(characterCanvas, BorderLayout.CENTER);
        add(buildShelf(headAccessories, lowerAccessories, avatars), BorderLayout.SOUTH);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                refresh();
            }
        });
    }

    @Override
    //draws the background
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(backgroundImage.getImage(), 0, 0, getWidth(), getHeight(), this);
    }
    private JPanel buildShelf(ArrayList<Accessory> headAccessories, ArrayList<Accessory> lowerAccessories, ArrayList<Avatar> avatars) {
        JPanel shelves = new JPanel(new GridLayout(3, 1, 0, 10));
        shelves.setOpaque(false);

        JPanel row1 = new JPanel(new BorderLayout(12, 0));
        row1.setOpaque(false);
        roundedPanel headBadge = new roundedPanel(18);
        headBadge.setPreferredSize(new Dimension(95, 68));
        headBadge.setLayout(new GridLayout(1, 1));
        JLabel hatLabel = new JLabel("🎩", SwingConstants.CENTER);
        hatLabel.setFont(new Font("SansSerif", Font.PLAIN, 28));
        headBadge.add(hatLabel);

        JPanel row2 = new JPanel(new BorderLayout(12, 0));
        row2.setOpaque(false);
        roundedPanel lowerBadge = new roundedPanel(18);
        lowerBadge.setPreferredSize(new Dimension(95, 68));
        lowerBadge.setLayout(new GridLayout(1, 1));
        JLabel tieLabel = new JLabel("👔", SwingConstants.CENTER);
        tieLabel.setFont(new Font("SansSerif", Font.PLAIN, 28));
        lowerBadge.add(tieLabel);

        JPanel row3 = new JPanel(new BorderLayout(12, 0));
        row3.setOpaque(false);
        roundedPanel avatarBadge = new roundedPanel(18);
        avatarBadge.setPreferredSize(new Dimension(95, 68));
        avatarBadge.setLayout(new GridLayout(1, 1));
        JLabel pawLabel = new JLabel("🐾", SwingConstants.CENTER);
        pawLabel.setFont(new Font("SansSerif", Font.PLAIN, 28));
        avatarBadge.add(pawLabel);

        roundedPanel headShelf = new roundedPanel(18);
        headShelf.setLayout(new GridLayout(1, 4, 10, 0));
        for (Accessory item : headAccessories) {
            headShelf.add(createItemButton(item, "HEAD"));
        }

        roundedPanel lowerShelf = new roundedPanel(18);
        lowerShelf.setLayout(new GridLayout(1, 4, 10, 0));
        for (Accessory item : lowerAccessories) {
            lowerShelf.add(createItemButton(item, "LOWER"));
        }

        roundedPanel avatarShelf = new roundedPanel(18);
        avatarShelf.setLayout(new GridLayout(1, 4, 10, 0));
        for (Avatar avatar : avatars) {
            avatarShelf.add(createItemButton(avatar, "AVATAR"));
        }

        row1.add(headBadge, BorderLayout.WEST);
        row1.add(headShelf, BorderLayout.CENTER);
        shelves.add(row1);

        row2.add(lowerBadge, BorderLayout.WEST);
        row2.add(lowerShelf, BorderLayout.CENTER);
        shelves.add(row2);

        row3.add(avatarBadge, BorderLayout.WEST);
        row3.add(avatarShelf, BorderLayout.CENTER);
        shelves.add(row3);

        return shelves;
    }
    private void refresh(){
        if (balanceLabel != null) {
            balanceLabel.setText(""+ getCoins());
        }
        if (characterCanvas != null) {
            add(characterCanvas, BorderLayout.CENTER);
            revalidate();
            characterCanvas.repaint();
        }
    }
    private int getCoins() {
        Window window = SwingUtilities.getWindowAncestor(this);
        if (window instanceof MainFrame mainFrame && mainFrame.getCurrentUser() != null) {
            try {
                return shopDAO.getUserBalance(mainFrame.getCurrentUser().getEmail());
            } catch (SQLException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }   

        }
        return 0;
    }
    private ImageIcon loadScaledIcon(String path, int width, int height) {
        ImageIcon raw = new ImageIcon(path);
        if (raw.getIconWidth() <= 0) {
            return null;
        }
        Image scaled = raw.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
        return new ImageIcon(scaled);
    } 
    private static class roundedPanel extends JPanel {
        private final int radius;

        public roundedPanel(int radius){
            this.radius = radius;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g){
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setColor(Color.WHITE);
            g2d.fillRoundRect(ALLBITS, ABORT, WIDTH, HEIGHT, WIDTH, HEIGHT);
        }

    
    }
    private JPanel buildTopbar(){
        JPanel topbar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        topbar.setOpaque(false);
        
        JLabel title = new JLabel("BALANCE");
        title.setFont(new Font("SansSerif", Font.BOLD, 24));

        balanceLabel = new JLabel(String.valueOf(getCoins()), coinIcon, SwingConstants.LEFT);
        balanceLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        balanceLabel.setIconTextGap(5);

        roundedPanel coinPanel = new roundedPanel(20);
        coinPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 8, 5));

        coinPanel.add(title);
        coinPanel.add(balanceLabel);

        topbar.add(coinPanel);
        return topbar;
    }
    private class CharacterCanvas extends JPanel {
        private final Image podiumImg;

        public CharacterCanvas() {
            setOpaque(false);
            ImageIcon rawPodium = new ImageIcon("src/ui/images/podium.png");
            podiumImg = rawPodium.getImage();
        }

        @Override
protected void paintComponent(Graphics g) {
    super.paintComponent(g);
    Graphics2D g2d = (Graphics2D) g;

    int cx = getWidth() / 2;
    int cy = getHeight() / 2;

    if (podiumImg != null) {
        g2d.drawImage(podiumImg, cx - 180, cy + 75, 360, 105, null);
    }

    if (activeAvatar != null && activeAvatar.getImage() != null) {
        Image avatarImg = new ImageIcon(activeAvatar.getImage()).getImage();

        int avatarW = 220;
        int avatarH = 230;
        int avatarX = cx - (avatarW / 2);
        int avatarY = cy - 95;
        g2d.drawImage(avatarImg, avatarX, avatarY, avatarW, avatarH, null);

        if (equippedLower != null && equippedLower.getImage() != null) {
            Image lowerImg = new ImageIcon(equippedLower.getImage()).getImage();
            int lowerW = 80;
            int lowerH = 80;
            int lowerX = avatarX + (int)(avatarW * activeAvatar.getLowerAnchorX()) - (lowerW / 2);
            int lowerY = avatarY + (int)(avatarH * activeAvatar.getLowerAnchorY()) - (lowerH / 2);
            g2d.drawImage(lowerImg, lowerX, lowerY, lowerW, lowerH, null);
        }

        if (equippedHead != null && equippedHead.getImage() != null) {
            Image headImg = new ImageIcon(equippedHead.getImage()).getImage();
            int headW = 100;
            int headH = 105;
            int headX = avatarX + (int)(avatarW * activeAvatar.getHeadAnchorX()) - (headW / 2);
            int headY = avatarY + (int)(avatarH * activeAvatar.getHeadAnchorY()) - (int)(headH * 0.85);
            g2d.drawImage(headImg, headX, headY, headW, headH, null);
        }
    }
}
    }
    private JButton createItemButton(Item item, String type){
        JButton button = new JButton (); 
        button.setFont(new Font("SansSerif", Font.BOLD, 10));
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setBackground(Color.WHITE);   
        ImageIcon img = loadScaledIcon(item.getImage(), 40, 40);
        button.setIcon(img);

        if (item.isOwned()) {
            button.setText("OWNED");
        } else {
            button.setText(item.getName() + " (" + item.getPrice() + ")");
        }

    button.addActionListener(e -> {
        try {
            if (!item.isOwned()) {
                boolean purchased = shopDAO.purchaseItem(userEmail, item.getName(), type, item.getPrice());
                if (!purchased) {
                    JOptionPane.showMessageDialog(this, "Not enough coins!");
                    return;
                }
                Window window = SwingUtilities.getWindowAncestor(this);
                if (window instanceof MainFrame mf && mf.getCurrentUser() != null) {
                    mf.getCurrentUser().getBalance().spendCoins(item.getPrice());
                }
                item.setOwned(true);
                button.setText("OWNED");
            }

            if (type.equals("AVATAR")) {
                activeAvatar = (Avatar) item;
                shopDAO.updateSelectedAvatar(userEmail, item.getName());
            } else if (type.equals("HEAD")) {
                equippedHead = (equippedHead == item) ? null : (Accessory) item;
                shopDAO.setEquippedItem(userEmail, "HEAD", equippedHead != null ? equippedHead.getName() : null);
            } else {
                equippedLower = (equippedLower == item) ? null : (Accessory) item;
                shopDAO.setEquippedItem(userEmail, "LOWER", equippedLower != null ? equippedLower.getName() : null);
            }

            refresh();
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
        }
    });

        return button;
    }
    public static ShopPanel createShopPanel (User current) throws SQLException {
        ShopDAO shopDAO = new ShopDAO();
        
        String userEmail = current.getEmail();
        Coin userCoins = current.getBalance();

        ArrayList<String> allItemNames = shopDAO.getOwnedItems(userEmail); 

        ArrayList<Avatar> avatars = new ArrayList<>();
        Avatar cat = new Avatar("Cat", "src/ui/images/cat.png", 0, new ArrayList<>(), 0.42, 0.14, 0.43, 0.56);
        cat.setOwned(true);
        avatars.add(cat);
        avatars.add(new Avatar("Dog", "src/ui/images/dog.png", 30, new ArrayList<>(), 0.50, 0.19, 0.50, 0.55));
        avatars.add(new Avatar("Chick", "src/ui/images/chick.png", 40, new ArrayList<>(), 0.50, 0.42, 0.50, 0.61));

        ArrayList<Accessory> headItems = new ArrayList<>();
        headItems.add(new Accessory("Top Hat", "src/ui/images/tophat.png", 15, "HEAD"));
        headItems.add(new Accessory("Wizard hat", "src/ui/images/wizardHat.png", 35, "HEAD"));

        ArrayList<Accessory> lowerItems = new ArrayList<>();
        lowerItems.add(new Accessory("Red Tie", "src/ui/images/tie.png", 10, "LOWER"));
        lowerItems.add(new Accessory("Bow Tie", "src/ui/images/bowtie.png", 20, "LOWER"));
        
        ArrayList<String> ownedNames = shopDAO.getOwnedItems(userEmail);
        for (Avatar a : avatars) {
            if (ownedNames.contains(a.getName())) {
                a.setOwned(true);
            }
        }
        for (Accessory acc : headItems) {
            if (ownedNames.contains(acc.getName())) {
                acc.setOwned(true);
            }
        }
        for (Accessory acc : lowerItems) {
            if (ownedNames.contains(acc.getName())) {
                acc.setOwned(true);
            }
        }

        Avatar initialAvatar = cat;
        String selectedAvatarName = shopDAO.getSelectedAvatar(userEmail);
        if (selectedAvatarName != null) {
            for (Avatar a : avatars) {
                if (a.getName().equalsIgnoreCase(selectedAvatarName)) {
                    initialAvatar = a;
                }
            }
        }

        ShopPanel myShoppanel = new ShopPanel(userEmail, userCoins, initialAvatar, headItems, lowerItems, avatars);

        ArrayList<String> selectedAccessories = shopDAO.getEquippedItems(userEmail);
        for (String accName : selectedAccessories) {
            for (Accessory acc : headItems) {
                if (acc.getName().equalsIgnoreCase(accName)) {
                    myShoppanel.equippedHead = acc;
                }
            }
            for (Accessory acc : lowerItems) {
                if (acc.getName().equalsIgnoreCase(accName)) {
                    myShoppanel.equippedLower = acc;
                }
            }
        }

        return myShoppanel;
    }
    public JPanel getCharacterCanvas() {
        characterCanvas.setPreferredSize(new Dimension(400, 1000));
        characterCanvas.setMinimumSize(new Dimension(400, 380));
        return characterCanvas;
    }
    }



