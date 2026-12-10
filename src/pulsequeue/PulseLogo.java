package pulsequeue;

import javax.swing.Icon;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

final class PulseLogo {
    private static final int BASE = 512;
    private static final Color TEAL = new Color(0x0F, 0x76, 0x6E);

    private PulseLogo() {
    }

    static Icon icon(int size) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                try {
                    g2.translate(x, y);
                    paint(g2, size);
                } finally {
                    g2.dispose();
                }
            }

            @Override
            public int getIconWidth() {
                return size;
            }

            @Override
            public int getIconHeight() {
                return size;
            }
        };
    }

    /** The logo at the sizes Windows uses for the title bar and taskbar. */
    static List<Image> windowIcons() {
        List<Image> images = new ArrayList<>();
        for (int size : new int[]{16, 24, 32, 48, 64}) {
            BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = image.createGraphics();
            try {
                paint(g2, size);
            } finally {
                g2.dispose();
            }
            images.add(image);
        }
        return images;
    }

    /** Draws a teal queue ticket with a white cross, perforation and dots. */
    static void paint(Graphics2D g, int size) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            double k = size / (double) BASE;
            g2.scale(k, k);

            Area ticket = new Area(new RoundRectangle2D.Double(66, 126, 380, 260, 40, 40));
            ticket.subtract(new Area(new Ellipse2D.Double(30, 220, 72, 72)));
            ticket.subtract(new Area(new Ellipse2D.Double(410, 220, 72, 72)));
            g2.setColor(TEAL);
            g2.fill(ticket);

            g2.setColor(Color.WHITE);
            g2.fill(new RoundRectangle2D.Double(248.5, 229.5, 136, 53, 10, 10));
            g2.fill(new RoundRectangle2D.Double(290, 188, 53, 136, 10, 10));

            for (double dotY : new double[]{206, 256, 301}) {
                g2.fill(new Ellipse2D.Double(121, dotY - 14, 28, 28));
            }

            g2.setStroke(new BasicStroke(9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                    0f, new float[]{14f, 12f}, 0f));
            g2.draw(new Line2D.Double(182, 157, 182, 343));
        } finally {
            g2.dispose();
        }
    }
}
