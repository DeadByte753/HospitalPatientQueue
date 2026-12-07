package pulsequeue;

import javax.swing.Icon;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

/** Small line icons drawn in code on an 18 by 18 grid, then scaled to any size. */
final class NavIcon implements Icon {
    enum Glyph { PLUS, SERVE, SEARCH, WAITING, SERVED, UNDO, EXIT, CLOCK, ALERT, ARROW, PEOPLE }

    private static final double GRID = 18;

    private final Glyph glyph;
    private final Color color;
    private final int size;

    NavIcon(Glyph glyph, Color color) {
        this(glyph, color, 18);
    }

    NavIcon(Glyph glyph, Color color, int size) {
        this.glyph = glyph;
        this.color = color;
        this.size = size;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            Theme.smooth(g2);
            g2.translate(x, y);
            g2.scale(size / GRID, size / GRID);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            draw(g2);
        } finally {
            g2.dispose();
        }
    }

    private void draw(Graphics2D g2) {
        switch (glyph) {
            case PLUS -> {
                g2.draw(new Line2D.Double(9, 3.5, 9, 14.5));
                g2.draw(new Line2D.Double(3.5, 9, 14.5, 9));
            }
            case SERVE -> {
                g2.draw(new Ellipse2D.Double(2, 2, 14, 14));
                Path2D.Double play = new Path2D.Double();
                play.moveTo(7.4, 5.8);
                play.lineTo(12.4, 9);
                play.lineTo(7.4, 12.2);
                play.closePath();
                g2.fill(play);
            }
            case SEARCH -> {
                g2.draw(new Ellipse2D.Double(2.5, 2.5, 9.5, 9.5));
                g2.draw(new Line2D.Double(10.8, 10.8, 15.5, 15.5));
            }
            case WAITING -> {
                for (double row : new double[]{4.5, 9, 13.5}) {
                    g2.fill(new Ellipse2D.Double(2.3, row - 1.3, 2.6, 2.6));
                    g2.draw(new Line2D.Double(7, row, 15.5, row));
                }
            }
            case SERVED -> {
                g2.draw(new Ellipse2D.Double(2, 2, 14, 14));
                Path2D.Double tick = new Path2D.Double();
                tick.moveTo(5.6, 9.2);
                tick.lineTo(8, 11.6);
                tick.lineTo(12.6, 6.6);
                g2.draw(tick);
            }
            case UNDO -> {
                Path2D.Double head = new Path2D.Double();
                head.moveTo(6.5, 3.5);
                head.lineTo(3, 7);
                head.lineTo(6.5, 10.5);
                g2.draw(head);
                Path2D.Double body = new Path2D.Double();
                body.moveTo(3, 7);
                body.lineTo(11, 7);
                body.quadTo(15.5, 7, 15.5, 11);
                body.quadTo(15.5, 15, 11, 15);
                body.lineTo(7, 15);
                g2.draw(body);
            }
            case EXIT -> {
                g2.draw(new RoundRectangle2D.Double(2.5, 2.5, 8, 13, 2, 2));
                g2.draw(new Line2D.Double(7.5, 9, 16, 9));
                Path2D.Double head = new Path2D.Double();
                head.moveTo(13, 6);
                head.lineTo(16, 9);
                head.lineTo(13, 12);
                g2.draw(head);
            }
            case CLOCK -> {
                g2.draw(new Ellipse2D.Double(2, 2, 14, 14));
                g2.draw(new Line2D.Double(9, 5.5, 9, 9));
                g2.draw(new Line2D.Double(9, 9, 11.8, 10.8));
            }
            case ALERT -> {
                Path2D.Double triangle = new Path2D.Double();
                triangle.moveTo(9, 2.5);
                triangle.lineTo(16, 15);
                triangle.lineTo(2, 15);
                triangle.closePath();
                g2.draw(triangle);
                g2.draw(new Line2D.Double(9, 7, 9, 10.3));
                g2.fill(new Ellipse2D.Double(8.1, 11.8, 1.8, 1.8));
            }
            case ARROW -> {
                g2.draw(new Line2D.Double(3, 9, 15, 9));
                Path2D.Double head = new Path2D.Double();
                head.moveTo(10, 4);
                head.lineTo(15, 9);
                head.lineTo(10, 14);
                g2.draw(head);
            }
            case PEOPLE -> {
                g2.draw(new Ellipse2D.Double(5.5, 2.5, 7, 7));
                Path2D.Double shoulders = new Path2D.Double();
                shoulders.moveTo(2.5, 16);
                shoulders.quadTo(3, 11, 9, 11);
                shoulders.quadTo(15, 11, 15.5, 16);
                g2.draw(shoulders);
            }
        }
    }

    /** A filled rounded square with the icon inside, used on statistic tiles. */
    static Icon badge(Glyph glyph, Color color, int box) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                try {
                    Theme.smooth(g2);
                    g2.setColor(Theme.tint(color));
                    g2.fill(new RoundRectangle2D.Double(x, y, box, box, 12, 12));
                } finally {
                    g2.dispose();
                }
                int inner = Math.round(box * 0.5f);
                new NavIcon(glyph, Theme.deep(color), inner).paintIcon(c, g, x + (box - inner) / 2, y + (box - inner) / 2);
            }

            @Override
            public int getIconWidth() {
                return box;
            }

            @Override
            public int getIconHeight() {
                return box;
            }
        };
    }

    @Override
    public int getIconWidth() {
        return size;
    }

    @Override
    public int getIconHeight() {
        return size;
    }
}
