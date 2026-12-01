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
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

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
            this.avatar = new PatientAvatar(patient);
            setPreferredSize(new Dimension(230, 38));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();

                g2.setColor(new Color(0, 0, 0, 40));
                g2.fill(new RoundRectangle2D.Double(3, 3, w - 4, h - 4, 14, 14));
                RoundRectangle2D shape = new RoundRectangle2D.Double(0, 0, w - 4, h - 4, 14, 14);
                g2.setColor(Color.WHITE);
                g2.fill(shape);
                g2.setColor(patient.getPriority().getColor());
                g2.setStroke(new BasicStroke(2f));
                g2.draw(shape);

                int iconY = (h - 4 - avatar.getIconHeight()) / 2;
                avatar.paintIcon(this, g2, 6, iconY);

                int textX = 6 + avatar.getIconWidth() + 8;
                g2.setColor(Color.BLACK);
                g2.setFont(getFont().deriveFont(Font.BOLD, 12f));
                g2.drawString(patient.getName(), textX, 15);
                g2.setColor(Color.DARK_GRAY);
                g2.setFont(getFont().deriveFont(Font.PLAIN, 11f));
                g2.drawString(patient.getId() + "  -  " + patient.getPriority() + "  -  Serving...", textX, 29);
            } finally {
                g2.dispose();
            }
        }
    }
}
