package pulsequeue;

import javax.swing.BorderFactory;
import javax.swing.ButtonModel;
import javax.swing.JButton;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

@SuppressWarnings("serial")
final class StyledButton extends JButton {
    static final Color BLUE = new Color(0x15, 0x65, 0xC0);
    static final Color GREEN = new Color(0x2E, 0x7D, 0x32);
    static final Color RED = new Color(0xC6, 0x28, 0x28);

    private static final int ARC = 18;
    private static final Color DISABLED = new Color(0xBD, 0xBD, 0xBD);

    private final Color color;
    private final boolean filled;

    private StyledButton(String text, Color color, boolean filled) {
        super(text);
        this.color = color;
        this.filled = filled;
        setFont(getFont().deriveFont(Font.BOLD, 13f));
        setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setForeground(filled ? Color.WHITE : color);
    }

    static StyledButton filled(String text, Color color) {
        return new StyledButton(text, color, true);
    }

    static StyledButton outlined(String text, Color color) {
        return new StyledButton(text, color, false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            ButtonModel model = getModel();
            Color base = isEnabled() ? color : DISABLED;
            RoundRectangle2D shape = new RoundRectangle2D.Double(1, 1, getWidth() - 2, getHeight() - 2, ARC, ARC);

            if (filled) {
                Color fill = base;
                if (model.isPressed()) {
                    fill = base.darker();
                } else if (model.isRollover()) {
                    fill = blend(base, Color.WHITE, 0.15);
                }
                g2.setColor(fill);
                g2.fill(shape);
            } else {
                Color fill = Color.WHITE;
                if (model.isPressed()) {
                    fill = blend(base, Color.WHITE, 0.80);
                } else if (model.isRollover()) {
                    fill = blend(base, Color.WHITE, 0.90);
                }
                g2.setColor(fill);
                g2.fill(shape);
                g2.setColor(base);
                g2.setStroke(new BasicStroke(1.5f));
                g2.draw(shape);
            }
        } finally {
            g2.dispose();
        }
        super.paintComponent(g);
    }

    private static Color blend(Color a, Color b, double amountOfB) {
        double k = 1 - amountOfB;
        return new Color(
                (int) Math.round(a.getRed() * k + b.getRed() * amountOfB),
                (int) Math.round(a.getGreen() * k + b.getGreen() * amountOfB),
                (int) Math.round(a.getBlue() * k + b.getBlue() * amountOfB));
    }
}
