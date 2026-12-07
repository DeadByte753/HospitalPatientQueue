package pulsequeue;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.RoundRectangle2D;

/** A label inside a rounded "pill" background, used for counts, chips and messages. */
@SuppressWarnings("serial")
final class Pill extends JLabel {
    private Color fill;
    private Color outline;

    Pill(Color fill, Color text) {
        this(fill, text, null);
    }

    Pill(Color fill, Color text, Color outline) {
        this.fill = fill;
        this.outline = outline;
        setForeground(text);
        setFont(Theme.font(Font.BOLD, 12f));
        setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        setIconTextGap(6);
        setOpaque(false);
    }

    void setColors(Color fill, Color text) {
        this.fill = fill;
        setForeground(text);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            Theme.smooth(g2);
            double h = getHeight() - 1;
            RoundRectangle2D shape = new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 1, h, h, h);
            g2.setColor(fill);
            g2.fill(shape);
            if (outline != null) {
                g2.setColor(outline);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(shape);
            }
        } finally {
            g2.dispose();
        }
        super.paintComponent(g);
    }
}
