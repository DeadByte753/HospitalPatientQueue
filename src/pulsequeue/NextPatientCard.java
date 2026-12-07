package pulsequeue;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

/** The highlighted card at the top of the dashboard that shows who will be served next. */
@SuppressWarnings("serial")
final class NextPatientCard extends JPanel {
    private static final int ARC = 18;
    private static final int AVATAR_SIZE = 54;

    private final JLabel avatar = new JLabel();
    private final JLabel name = new JLabel();
    private final Pill priority = new Pill(Color.WHITE, Theme.TEXT);
    private final JLabel detail = new JLabel();
    private final StyledButton serveButton = StyledButton.light("Serve now", Theme.ACCENT_DARK)
            .withIcon(new NavIcon(NavIcon.Glyph.SERVE, Theme.ACCENT_DARK));

    NextPatientCard() {
        super(new BorderLayout(18, 0));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));
        setPreferredSize(new Dimension(540, 156));
        serveButton.setToolTipText("Serve Next Patient");

        JLabel eyebrow = new JLabel("NEXT IN LINE");
        eyebrow.setFont(Theme.font(Font.BOLD, 11.5f));
        eyebrow.setForeground(new Color(255, 255, 255, 190));
        eyebrow.setAlignmentX(Component.LEFT_ALIGNMENT);

        name.setFont(Theme.font(Font.BOLD, 22f));
        name.setForeground(Color.WHITE);
        name.setAlignmentX(Component.LEFT_ALIGNMENT);
        Theme.roomy(name);
        Theme.roomy(eyebrow);
        Theme.roomy(detail);

        priority.setFont(Theme.font(Font.BOLD, 11.5f));
        priority.setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));
        detail.setFont(Theme.font(Font.PLAIN, 12.5f));
        detail.setForeground(new Color(255, 255, 255, 215));

        JPanel meta = new JPanel();
        meta.setOpaque(false);
        meta.setLayout(new BoxLayout(meta, BoxLayout.X_AXIS));
        meta.add(priority);
        meta.add(Box.createHorizontalStrut(10));
        meta.add(detail);
        meta.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(Box.createVerticalGlue());
        text.add(eyebrow);
        text.add(Box.createVerticalStrut(4));
        text.add(name);
        text.add(Box.createVerticalStrut(8));
        text.add(meta);
        text.add(Box.createVerticalGlue());

        JPanel avatarHolder = new JPanel(new GridBagLayout());
        avatarHolder.setOpaque(false);
        avatarHolder.add(avatar);

        serveButton.setFont(Theme.font(Font.BOLD, 13.5f));
        serveButton.setBorder(BorderFactory.createEmptyBorder(11, 18, 11, 18));
        JPanel buttonHolder = new JPanel(new GridBagLayout());
        buttonHolder.setOpaque(false);
        buttonHolder.add(serveButton);

        add(avatarHolder, BorderLayout.WEST);
        add(text, BorderLayout.CENTER);
        add(buttonHolder, BorderLayout.EAST);
        update(null, 0);
    }

    void onServe(Runnable action) {
        serveButton.addActionListener(e -> action.run());
    }

    void setServeEnabled(boolean enabled) {
        serveButton.setEnabled(enabled);
    }

    void update(Patient next, int waitingCount) {
        if (next == null) {
            avatar.setIcon(new EmptyAvatar());
            name.setText("No one is waiting");
            priority.setVisible(false);
            detail.setText("Register a patient to start the queue.");
            return;
        }
        avatar.setIcon(new PatientAvatar(next, AVATAR_SIZE));
        name.setText(next.getName());
        priority.setText(next.getPriority().getLabel() + " priority");
        priority.setColors(Color.WHITE, Theme.deep(next.getPriority().getColor()));
        priority.setVisible(true);
        int behind = waitingCount - 1;
        detail.setText(next.getId() + "   ·   "
                + (behind <= 0 ? "No one else waiting" : behind + " more waiting"));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            Theme.smooth(g2);
            int w = getWidth();
            int h = getHeight();
            RoundRectangle2D card = new RoundRectangle2D.Double(0, 0, w, h, ARC, ARC);
            g2.setPaint(new GradientPaint(0, 0, Theme.ACCENT_DARK, w, h, Theme.BLUE));
            g2.fill(card);
            g2.clip(card);

            g2.setColor(new Color(255, 255, 255, 22));
            g2.fill(new Ellipse2D.Double(w - 200, -90, 260, 260));
            g2.setColor(new Color(255, 255, 255, 14));
            g2.fill(new Ellipse2D.Double(w - 330, h - 60, 200, 200));

            Path2D.Double pulse = new Path2D.Double();
            double y = h * 0.72;
            pulse.moveTo(w * 0.40, y);
            pulse.lineTo(w * 0.55, y);
            pulse.lineTo(w * 0.59, y - 26);
            pulse.lineTo(w * 0.635, y + 22);
            pulse.lineTo(w * 0.67, y - 12);
            pulse.lineTo(w * 0.70, y);
            pulse.lineTo(w * 1.02, y);
            g2.setColor(new Color(255, 255, 255, 30));
            g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(pulse);
        } finally {
            g2.dispose();
        }
    }

    /** A dashed empty circle shown when nobody is waiting. */
    private static final class EmptyAvatar implements Icon {
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                Theme.smooth(g2);
                g2.setColor(new Color(255, 255, 255, 150));
                g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                        10f, new float[]{5f, 5f}, 0f));
                g2.draw(new Ellipse2D.Double(x + 1, y + 1, AVATAR_SIZE - 2, AVATAR_SIZE - 2));
                new NavIcon(NavIcon.Glyph.PEOPLE, new Color(255, 255, 255, 190), 22)
                        .paintIcon(c, g2, x + (AVATAR_SIZE - 22) / 2, y + (AVATAR_SIZE - 22) / 2);
            } finally {
                g2.dispose();
            }
        }

        @Override
        public int getIconWidth() {
            return AVATAR_SIZE;
        }

        @Override
        public int getIconHeight() {
            return AVATAR_SIZE;
        }
    }
}
