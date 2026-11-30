package ui;

import javax.swing.*;
import java.awt.*;
import java.io.File;

public class Theme {
    // ==================== RENKLER ====================
    public static final Color SKY_BLUE       = new Color(135, 198, 238); // Ana ekranlar arka planı
    public static final Color CREAM_BG       = new Color(250, 247, 240); // Login / Reset / Test arka planı
    public static final Color CARD_WHITE     = Color.WHITE;

    public static final Color TITLE_BLUE     = new Color(36, 56, 210);   // Kart başlıkları (Badges, Comments...)
    public static final Color ACCENT_BLUE    = new Color(46, 134, 255);  // Reset Password / Enter butonları
    public static final Color RANK_GREEN     = new Color(34, 139, 34);

    public static final Color BTN_GREEN      = new Color(149, 201, 149); // Take test again
    public static final Color BTN_PURPLE     = new Color(155, 155, 255); // Change password / Share / Add
    public static final Color BTN_PINK       = new Color(255, 155, 155); // Log out / Cancel / Remove
    public static final Color BTN_CLOSE_RED  = new Color(255, 95, 120);  // Dialog kapatma (×)
    public static final Color BTN_DISABLED   = new Color(210, 210, 210);

    public static final Color BADGE_UNLOCKED = new Color(255, 244, 180);
    public static final Color BADGE_LOCKED   = new Color(185, 185, 185);

    public static final Color TEXT_PRIMARY   = Color.BLACK;
    public static final Color TEXT_MUTED     = Color.GRAY;
    public static final Color BORDER_LIGHT   = new Color(225, 225, 225);

    // ==================== ÖLÇÜLER ====================
    public static final int CARD_RADIUS      = 24;
    public static final int BUTTON_RADIUS    = 12;
    public static final int INPUT_RADIUS     = 14;
    public static final int SIDEBAR_WIDTH    = 72;

    // ==================== FONTLAR (Baloo Bhai 2) ====================
    private static Font regularFont;

    static {
        try {
            regularFont = Font.createFont(Font.TRUETYPE_FONT, new File("BalooBhai-Regular.ttf"));

            GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
            ge.registerFont(regularFont);
        } catch (Exception e) {
            System.err.println("Font yüklenemedi, SansSerif kullanılacak: " + e.getMessage());
            regularFont = new Font("SansSerif", Font.PLAIN, 14);
        }
    }

    public static Font regular(float size) {
        return regularFont.deriveFont(size);
    }

    /**
     * Main.java içinde MainFrame açılmadan önce 1 kez çağrılır.
     */
    public static void applyGlobalDefaults() {
        Font defaultRegular = regular(14f);

        UIManager.put("Label.font", defaultRegular);
        UIManager.put("TextField.font", defaultRegular);
        UIManager.put("PasswordField.font", defaultRegular);
        UIManager.put("TextArea.font", defaultRegular);
    }
}
