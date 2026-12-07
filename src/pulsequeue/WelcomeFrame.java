package pulsequeue;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.RadialGradientPaint;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.util.List;
import java.util.stream.Collectors;

/** The opening window: the brand on the left, a short introduction and the Start button on the right. */
@SuppressWarnings("serial")
public final class WelcomeFrame extends JFrame {
    public WelcomeFrame() {
        super("PulseQueue");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setIconImages(PulseLogo.windowIcons());

        StyledButton startButton = StyledButton.primary("Start")
                .withIconAfterText(new NavIcon(NavIcon.Glyph.ARROW, Color.WHITE, 16));
        startButton.setFont(Theme.font(Font.BOLD, 15f));
        startButton.setBorder(BorderFactory.createEmptyBorder(12, 34, 12, 30));
        startButton.addActionListener(e -> start());

        JPanel root = new JPanel(new BorderLayout());
        root.add(new BrandPanel(), BorderLayout.WEST);
        root.add(buildIntro(startButton), BorderLayout.CENTER);
        setContentPane(root);
        getRootPane().setDefaultButton(startButton);

        setSize(920, 580);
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

    private static JComponent buildIntro(StyledButton startButton) {
        JPanel intro = new JPanel();
        intro.setBackground(Color.WHITE);
        intro.setLayout(new BoxLayout(intro, BoxLayout.Y_AXIS));
        intro.setBorder(BorderFactory.createEmptyBorder(46, 52, 36, 52));

        JLabel eyebrow = Theme.roomy(new JLabel("WELCOME"));
        eyebrow.setFont(Theme.font(Font.BOLD, 12f));
        eyebrow.setForeground(Theme.ACCENT);

        JLabel heading = Theme.roomy(new JLabel("<html>The most urgent patient,<br>always first.</html>"));
        heading.setFont(Theme.font(Font.BOLD, 28f));
        heading.setForeground(Theme.TEXT);

        JLabel body = new JLabel("<html>Register patients, rank them by triage priority,<br>"
                + "and serve them in the right order, with a clear<br>view of who is next.</html>");
        body.setFont(Theme.font(Font.PLAIN, 14f));
        body.setForeground(Theme.TEXT_MUTED);

        JLabel hint = new JLabel("Patients are saved when you exit and loaded again when you start.");
        hint.setFont(Theme.font(Font.PLAIN, 12f));
        hint.setForeground(Theme.TEXT_SOFT);

        intro.add(Box.createVerticalGlue());
        add(intro, eyebrow);
        intro.add(Box.createVerticalStrut(10));
        add(intro, heading);
        intro.add(Box.createVerticalStrut(12));
        add(intro, body);
        intro.add(Box.createVerticalStrut(24));
        add(intro, priorityRow(Priority.HIGH, "Critical cases are seen first"));
        intro.add(Box.createVerticalStrut(10));
        add(intro, priorityRow(Priority.MEDIUM, "Urgent cases are seen next"));
        intro.add(Box.createVerticalStrut(10));
        add(intro, priorityRow(Priority.LOW, "Stable cases wait their turn"));
        intro.add(Box.createVerticalStrut(30));
        add(intro, startButton);
        intro.add(Box.createVerticalStrut(12));
        add(intro, hint);
        intro.add(Box.createVerticalGlue());
        return intro;
    }

    private static void add(JPanel parent, JComponent child) {
        child.setAlignmentX(Component.LEFT_ALIGNMENT);
        parent.add(child);
    }

    private static JComponent priorityRow(Priority priority, String description) {
        JLabel icon = new JLabel(new PriorityBadge(priority));

        JLabel name = new JLabel(priority.getLabel());
        name.setFont(Theme.font(Font.BOLD, 14f));
        name.setForeground(Theme.TEXT);
        JLabel text = new JLabel(description);
        text.setFont(Theme.font(Font.PLAIN, 12.5f));
        text.setForeground(Theme.TEXT_MUTED);

        JPanel words = new JPanel();
        words.setOpaque(false);
        words.setLayout(new BoxLayout(words, BoxLayout.Y_AXIS));
        words.add(name);
        words.add(text);

        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);
        row.add(icon, BorderLayout.WEST);
        row.add(words, BorderLayout.CENTER);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
        return row;
    }

    /** A tinted rounded square with a solid dot in the priority color. */
    private record PriorityBadge(Priority priority) implements javax.swing.Icon {
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                Theme.smooth(g2);
                g2.setColor(Theme.tint(priority.getColor()));
                g2.fillRoundRect(x, y, 36, 36, 12, 12);
                g2.setColor(priority.getColor());
                g2.fillOval(x + 12, y + 12, 12, 12);
            } finally {
                g2.dispose();
            }
        }

        @Override
        public int getIconWidth() {
            return 36;
        }

        @Override
        public int getIconHeight() {
            return 36;
        }
    }

    /** The dark left side with soft glows, a faint pulse line, the logo and the team credit. */
    private static final class BrandPanel extends JPanel {
        BrandPanel() {
            super(new BorderLayout());
            setPreferredSize(new Dimension(380, 0));

            JLabel logo = new JLabel(PulseLogo.icon(112));
            logo.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel name = new JLabel("PulseQueue");
            name.setBorder(BorderFactory.createEmptyBorder(0, 3, 0, 3));
            name.setFont(Theme.font(Font.BOLD, 32f));
            name.setForeground(Color.WHITE);
            name.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel tagline = new JLabel("Priority triage, made clear");
            tagline.setFont(Theme.font(Font.PLAIN, 14.5f));
            tagline.setForeground(Theme.SIDEBAR_MUTED);
            tagline.setAlignmentX(Component.CENTER_ALIGNMENT);

            JPanel stack = new JPanel();
            stack.setOpaque(false);
            stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));
            stack.add(logo);
            stack.add(Box.createVerticalStrut(20));
            stack.add(name);
            stack.add(Box.createVerticalStrut(6));
            stack.add(tagline);

            JPanel center = new JPanel(new GridBagLayout());
            center.setOpaque(false);
            center.add(stack);

            String names = joinNames(StaffPanel.GROUP_MEMBERS);
            JLabel credit = new JLabel("<html><div style='text-align:center;width:290px'>Made by " + names + "</div></html>",
                    SwingConstants.CENTER);
            credit.setFont(Theme.font(Font.PLAIN, 12f));
            credit.setForeground(Theme.SIDEBAR_MUTED);
            credit.setBorder(BorderFactory.createEmptyBorder(0, 20, 26, 20));

            add(center, BorderLayout.CENTER);
            add(credit, BorderLayout.SOUTH);
        }

        private static String joinNames(List<StaffPanel.Member> members) {
            List<String> names = members.stream().map(StaffPanel.Member::fullName).collect(Collectors.toList());
            if (names.size() <= 1) {
                return String.join("", names);
            }
            return String.join(", ", names.subList(0, names.size() - 1)) + " and " + names.get(names.size() - 1);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                Theme.smooth(g2);
                int w = getWidth();
                int h = getHeight();
                g2.setColor(Theme.SIDEBAR);
                g2.fillRect(0, 0, w, h);

                glow(g2, w * 0.15f, h * 0.12f, 300, Theme.ACCENT, 95);
                glow(g2, w * 0.95f, h * 0.95f, 320, Theme.BLUE, 110);

                Path2D.Double pulse = new Path2D.Double();
                double y = h * 0.80;
                pulse.moveTo(-10, y);
                pulse.lineTo(w * 0.42, y);
                pulse.lineTo(w * 0.48, y - 34);
                pulse.lineTo(w * 0.55, y + 30);
                pulse.lineTo(w * 0.61, y - 16);
                pulse.lineTo(w * 0.65, y);
                pulse.lineTo(w + 10, y);
                g2.setColor(new Color(255, 255, 255, 26));
                g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(pulse);
            } finally {
                g2.dispose();
            }
        }

        private static void glow(Graphics2D g2, float cx, float cy, float radius, Color color, int strength) {
            g2.setPaint(new RadialGradientPaint(new Point2D.Float(cx, cy), radius,
                    new float[]{0f, 1f},
                    new Color[]{Theme.alpha(color, strength), Theme.alpha(color, 0)}));
            g2.fillRect(0, 0, (int) (cx + radius), (int) (cy + radius));
        }
    }
}
