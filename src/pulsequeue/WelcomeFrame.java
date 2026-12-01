package pulsequeue;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GradientPaint;
import java.awt.GridBagLayout;
import java.awt.RenderingHints;
import java.awt.Component;
import java.awt.geom.RoundRectangle2D;
import javax.swing.Box;

@SuppressWarnings("serial")
public final class WelcomeFrame extends JFrame {
    private static final Color DEEP_BLUE = new Color(0x0D, 0x47, 0xA1);
    private static final Color MID_BLUE = new Color(0x15, 0x65, 0xC0);
    private static final Color SOFT_TEXT = new Color(0x5F, 0x6B, 0x7A);

    public WelcomeFrame() {
        super("PulseQueue");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setContentPane(new BackgroundPanel());
        setSize(680, 500);
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private void start() {
        dispose();
        PatientQueue queue = new PatientQueue();
        PatientStore.LoadResult result = PatientStore.load(PatientStore.DEFAULT_FILE, queue);
        if (!result.ok()) {
            JOptionPane.showMessageDialog(null, result.error() + "\nThe queue will start empty.",
                    "Could not load patients", JOptionPane.WARNING_MESSAGE);
        } else if (result.skipped() > 0) {
            JOptionPane.showMessageDialog(null, result.skipped() + " saved line(s) were broken or duplicated and were skipped.",
                    "Some patients were skipped", JOptionPane.WARNING_MESSAGE);
        }
        new QueueFrame(queue).setVisible(true);
    }

    private final class BackgroundPanel extends JPanel {
        BackgroundPanel() {
            super(new GridBagLayout());
            setOpaque(true);
            add(buildCard());
        }

        private JComponent buildCard() {
            CardPanel card = new CardPanel();
            card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
            card.setBorder(BorderFactory.createEmptyBorder(34, 48, 30, 48));
            card.setPreferredSize(new Dimension(560, 400));

            JLabel logo = new JLabel(PulseLogo.icon(104));
            logo.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel title = new JLabel("PulseQueue");
            title.setFont(new Font("SansSerif", Font.BOLD, 36));
            title.setForeground(DEEP_BLUE);
            title.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel tagline = new JLabel("Priority triage, made clear");
            tagline.setFont(new Font("SansSerif", Font.PLAIN, 15));
            tagline.setForeground(SOFT_TEXT);
            tagline.setAlignmentX(Component.CENTER_ALIGNMENT);

            JPanel legend = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 0));
            legend.setOpaque(false);
            legend.add(legendItem("High", new Color(0xD3, 0x2F, 0x2F)));
            legend.add(legendItem("Medium", new Color(0xF5, 0x7C, 0x00)));
            legend.add(legendItem("Low", new Color(0x38, 0x8E, 0x3C)));
            legend.setAlignmentX(Component.CENTER_ALIGNMENT);
            legend.setMaximumSize(new Dimension(400, 28));

            StyledButton start = StyledButton.filled("Start", MID_BLUE);
            start.setFont(new Font("SansSerif", Font.BOLD, 16));
            start.setBorder(BorderFactory.createEmptyBorder(12, 56, 12, 56));
            start.setAlignmentX(Component.CENTER_ALIGNMENT);
            start.addActionListener(e -> start());

            JLabel hint = new JLabel("The most urgent patient is always called first");
            hint.setFont(new Font("SansSerif", Font.ITALIC, 12));
            hint.setForeground(SOFT_TEXT);
            hint.setAlignmentX(Component.CENTER_ALIGNMENT);
            hint.setHorizontalAlignment(SwingConstants.CENTER);
            hint.setPreferredSize(new Dimension(440, 18));
            hint.setMaximumSize(new Dimension(440, 18));

            card.add(logo);
            card.add(Box.createVerticalStrut(14));
            card.add(title);
            card.add(Box.createVerticalStrut(4));
            card.add(tagline);
            card.add(Box.createVerticalStrut(22));
            card.add(legend);
            card.add(Box.createVerticalStrut(26));
            card.add(start);
            card.add(Box.createVerticalStrut(14));
            card.add(hint);
            return card;
        }

        private JComponent legendItem(String text, Color color) {
            JLabel label = new JLabel(text, new Dot(color), SwingConstants.LEFT);
            label.setFont(new Font("SansSerif", Font.BOLD, 13));
            label.setForeground(color.darker());
            label.setIconTextGap(6);
            label.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 6));
            return label;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();

                g2.setPaint(new GradientPaint(0, 0, new Color(0xE3, 0xF2, 0xFD), 0, h, MID_BLUE));
                g2.fillRect(0, 0, w, h);

                g2.setColor(new Color(255, 255, 255, 26));
                int arm = 26;
                for (int x = 0; x < w; x += 120) {
                    for (int y = 0; y < h; y += 120) {
                        g2.fillRect(x + 60 - arm / 2, y + 60 - 4, arm, 8);
                        g2.fillRect(x + 60 - 4, y + 60 - arm / 2, 8, arm);
                    }
                }
            } finally {
                g2.dispose();
            }
        }
    }

    private static final class CardPanel extends JPanel {
        CardPanel() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();
                for (int i = 10; i >= 1; i--) {
                    g2.setColor(new Color(13, 71, 161, 5));
                    g2.fill(new RoundRectangle2D.Double(-i + 4, -i + 8, w + 2 * i - 8, h + 2 * i - 8, 26 + i, 26 + i));
                }
                g2.setColor(Color.WHITE);
                g2.fill(new RoundRectangle2D.Double(0, 0, w - 4, h - 6, 26, 26));
            } finally {
                g2.dispose();
            }
        }
    }

    private static final class Dot implements javax.swing.Icon {
        private final Color color;

        Dot(Color color) {
            this.color = color;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.fillOval(x, y + 2, 12, 12);
            } finally {
                g2.dispose();
            }
        }

        @Override
        public int getIconWidth() {
            return 12;
        }

        @Override
        public int getIconHeight() {
            return 16;
        }
    }
}
