package ui;

import javax.swing.*;
import java.awt.*;

public class RoundedButton extends JButton {
    private final int cornerRadius;
    private final Color bgColor;
    private final Color hoverColor;

    public RoundedButton(String text, Color bgColor, int cornerRadius) {
        super(text);
        this.bgColor = bgColor;
        this.hoverColor = bgColor.darker();
        this.cornerRadius = cornerRadius;

        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(false);
        setForeground(Color.BLACK);
        setFont(new Font("SansSerif", Font.BOLD, 15));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(getModel().isRollover() ? hoverColor : bgColor);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), cornerRadius, cornerRadius);
        g2.dispose();

        super.paintComponent(g);
    }
}