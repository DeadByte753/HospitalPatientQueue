package pulsequeue;

import javax.swing.Icon;
import javax.swing.JComponent;
import javax.swing.JLayeredPane;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.RoundRectangle2D;

/** Slides a small patient card from the waiting table to the served table in about one second. */
final class ServeAnimation {
    private static final double DURATION_SECONDS = 1.0;
    private static final int TICK_MS = 16;
    private static final int ARC_HEIGHT = 40;

    private ServeAnimation() {
    }

    static void play(JLayeredPane layer, Patient patient, Point from, Point to, Runnable onFinish) {
        MovingPatientCard card = new MovingPatientCard(patient);
        card.setSize(card.getPreferredSize());
        card.setLocation(from);
        layer.add(card, JLayeredPane.DRAG_LAYER);

        long startNanos = System.nanoTime();
        Timer timer = new Timer(TICK_MS, null);
        timer.addActionListener(e -> {
            double elapsed = (System.nanoTime() - startNanos) / 1_000_000_000.0;
            double t = Math.min(1.0, elapsed / DURATION_SECONDS);
            double eased = t < 0.5 ? 2 * t * t : 1 - Math.pow(-2 * t + 2, 2) / 2;

            int x = (int) Math.round(from.x + (to.x - from.x) * eased);
            int y = (int) Math.round(from.y + (to.y - from.y) * eased - Math.sin(Math.PI * t) * ARC_HEIGHT);
            card.setLocation(x, y);

            if (t >= 1.0) {
                timer.stop();
                layer.remove(card);
                layer.repaint();
                onFinish.run();
            }
        });
        timer.start();
    }

    @SuppressWarnings("serial")
    private static final class MovingPatientCard extends JComponent {
        private final Patient patient;
        private final Icon avatar;

        MovingPatientCard(Patient patient) {
            this.patient = patient;
            this.avatar = new PatientAvatar(patient, 30);
            setPreferredSize(new Dimension(250, 50));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                Theme.smooth(g2);
                int w = getWidth() - 4;
                int h = getHeight() - 5;

                g2.setColor(new Color(15, 23, 42, 30));
                g2.fill(new RoundRectangle2D.Double(2, 4, w, h, 14, 14));
                RoundRectangle2D shape = new RoundRectangle2D.Double(0, 0, w, h, 14, 14);
                g2.setColor(Color.WHITE);
                g2.fill(shape);
                g2.setColor(Theme.BORDER);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(shape);
                g2.setColor(patient.getPriority().getColor());
                g2.fill(new RoundRectangle2D.Double(0, 0, 5, h, 5, 5));

                avatar.paintIcon(this, g2, 14, (h - avatar.getIconHeight()) / 2);

                int textX = 14 + avatar.getIconWidth() + 10;
                g2.setColor(Theme.TEXT);
                g2.setFont(Theme.font(Font.BOLD, 13f));
                g2.drawString(patient.getName(), textX, 19);
                g2.setColor(Theme.ACCENT_DARK);
                g2.setFont(Theme.font(Font.PLAIN, 11.5f));
                g2.drawString("Serving  ·  " + patient.getId(), textX, 35);
            } finally {
                g2.dispose();
            }
        }
    }
}
