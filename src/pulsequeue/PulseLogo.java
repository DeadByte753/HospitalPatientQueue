package pulsequeue;

import javax.swing.Icon;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

final class PulseLogo {
    private static final int BASE = 512;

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

    static void paint(Graphics2D g, int size) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            double k = size / (double) BASE;
            g2.scale(k, k);

            RoundRectangle2D tile = new RoundRectangle2D.Double(0, 0, BASE, BASE, 112, 112);
            g2.setPaint(new GradientPaint(0, 0, new Color(0x00, 0x89, 0x7B), BASE, BASE, new Color(0x15, 0x65, 0xC0)));
            g2.fill(tile);

            g2.setColor(new Color(255, 255, 255, 40));
            g2.fill(new Ellipse2D.Double(-120, -160, 420, 420));

            Path2D.Double pulse = new Path2D.Double();
            double y = 280;
            pulse.moveTo(58, y);
            pulse.lineTo(150, y);
            pulse.lineTo(190, 200);
            pulse.lineTo(236, 352);
            pulse.lineTo(276, 232);
            pulse.lineTo(306, y);
            pulse.lineTo(352, y);
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(30f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(pulse);

            Color[] colors = {
                    new Color(0xD3, 0x2F, 0x2F),
                    new Color(0xF5, 0x7C, 0x00),
                    new Color(0x38, 0x8E, 0x3C)
            };
            double[] dotY = {176, 256, 336};
            for (int i = 0; i < dotY.length; i++) {
                g2.setColor(colors[i]);
                g2.fill(new Ellipse2D.Double(392, dotY[i] - 26, 52, 52));
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(6f));
                g2.draw(new Ellipse2D.Double(392, dotY[i] - 26, 52, 52));
            }
        } finally {
            g2.dispose();
        }
    }
}
