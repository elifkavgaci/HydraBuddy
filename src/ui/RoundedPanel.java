package ui;

import javax.swing.*;
import java.awt.*;

public class RoundedPanel extends JPanel {
    private final int cornerRadius;
    private final Color bgColor;
    private final boolean hasShadow;

    public RoundedPanel(int cornerRadius, Color bgColor, boolean hasShadow) {
        this.cornerRadius = cornerRadius;
        this.bgColor = bgColor;
        this.hasShadow = hasShadow;
        setOpaque(false);
    }

    public RoundedPanel(int cornerRadius, Color bgColor) {
        this(cornerRadius, bgColor, true);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int shadowOffset = hasShadow ? 4 : 0;
        int w = getWidth() - shadowOffset;
        int h = getHeight() - shadowOffset;

        if (hasShadow) {
            g2.setColor(new Color(0, 0, 0, 28));
            g2.fillRoundRect(shadowOffset / 2, shadowOffset, w, h, cornerRadius, cornerRadius);
        }

        g2.setColor(bgColor);
        g2.fillRoundRect(0, 0, w, h, cornerRadius, cornerRadius);
        g2.dispose();
    }
}