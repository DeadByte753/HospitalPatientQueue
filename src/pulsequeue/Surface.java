package pulsequeue;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.geom.RoundRectangle2D;

/** A white rounded panel with a thin border and a soft shadow underneath. */
@SuppressWarnings("serial")
class Surface extends JPanel {
    static final int SHADOW = 3;
    private static final int ARC = 16;

    Surface(LayoutManager layout) {
        super(layout);
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            Theme.smooth(g2);
            double w = getWidth() - 1;
            double h = getHeight() - SHADOW - 1;
            g2.setColor(new Color(15, 23, 42, 8));
            g2.fill(new RoundRectangle2D.Double(0, 3, w, h, ARC, ARC));
            g2.setColor(new Color(15, 23, 42, 10));
            g2.fill(new RoundRectangle2D.Double(0, 1.5, w, h, ARC, ARC));

            RoundRectangle2D card = new RoundRectangle2D.Double(0.5, 0.5, w - 0.5, h, ARC, ARC);
            g2.setColor(Theme.SURFACE);
            g2.fill(card);
            g2.setColor(Theme.BORDER);
            g2.setStroke(new BasicStroke(1f));
            g2.draw(card);
        } finally {
            g2.dispose();
        }
    }
}
