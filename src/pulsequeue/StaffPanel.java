package pulsequeue;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.util.List;

/** The "Care team" list in the sidebar: each group member as a doctor, nurse or receptionist. */
@SuppressWarnings("serial")
public final class StaffPanel extends JPanel {
    public enum Role {
        DOCTOR("Doctor"),
        NURSE("Nurse"),
        RECEPTIONIST("Receptionist");

        private final String label;

        Role(String label) {
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    public record Member(String fullName, Role role) {
    }

    public static final List<Member> GROUP_MEMBERS = List.of(
            new Member("Clouie", Role.NURSE),
            new Member("Ellesha", Role.NURSE),
            new Member("Emmanuel", Role.RECEPTIONIST),
            new Member("Justin", Role.DOCTOR),
            new Member("Xandie", Role.DOCTOR)
    );

    public StaffPanel(List<Member> members) {
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        JLabel heading = new JLabel("CARE TEAM");
        heading.setFont(Theme.font(Font.BOLD, 11f));
        heading.setForeground(Theme.SIDEBAR_MUTED);
        heading.setBorder(BorderFactory.createEmptyBorder(0, 10, 8, 0));
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(heading);

        for (Member member : members) {
            add(createRow(member));
        }
    }

    private static JComponent createRow(Member member) {
        JLabel name = new JLabel(member.fullName());
        name.setFont(Theme.font(Font.BOLD, 13f));
        name.setForeground(Theme.SIDEBAR_TEXT);

        JLabel role = new JLabel(member.role().toString());
        role.setFont(Theme.font(Font.PLAIN, 11.5f));
        role.setForeground(Theme.SIDEBAR_MUTED);

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(Box.createVerticalGlue());
        text.add(name);
        text.add(role);
        text.add(Box.createVerticalGlue());

        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        row.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
        row.add(new FigureBadge(member.role()), BorderLayout.WEST);
        row.add(text, BorderLayout.CENTER);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
        return row;
    }

    private static Color roleColor(Role role) {
        return switch (role) {
            case DOCTOR -> new Color(0x3B, 0x82, 0xF6);
            case NURSE -> new Color(0x14, 0xB8, 0xA6);
            case RECEPTIONIST -> new Color(0xA7, 0x8B, 0xFA);
        };
    }

    /** A round badge showing the head and shoulders of the role's character. */
    private static final class FigureBadge extends JComponent {
        private static final int SIZE = 34;
        private final Role role;
        private final StaffFigure figure;

        FigureBadge(Role role) {
            this.role = role;
            this.figure = new StaffFigure(role, 0.36);
            Dimension size = new Dimension(SIZE, SIZE);
            setPreferredSize(size);
            setMinimumSize(size);
            setMaximumSize(size);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                Theme.smooth(g2);
                int y = (getHeight() - SIZE) / 2;
                Ellipse2D circle = new Ellipse2D.Double(0, y, SIZE, SIZE);
                g2.setColor(Theme.blend(roleColor(role), Theme.SIDEBAR, 0.72));
                g2.fill(circle);
                g2.clip(circle);
                g2.translate((SIZE - StaffFigure.BASE_WIDTH * 0.36) / 2, y + 2);
                figure.paintFigure(g2);
            } finally {
                g2.dispose();
            }
            Graphics2D ring = (Graphics2D) g.create();
            try {
                Theme.smooth(ring);
                ring.setColor(Theme.alpha(roleColor(role), 160));
                ring.setStroke(new BasicStroke(1.5f));
                ring.draw(new Ellipse2D.Double(0.75, (getHeight() - SIZE) / 2.0 + 0.75, SIZE - 1.5, SIZE - 1.5));
            } finally {
                ring.dispose();
            }
        }
    }

    /** A small cartoon of a doctor, nurse or receptionist, drawn with shapes. */
    private static final class StaffFigure {
        static final int BASE_WIDTH = 90;
        private static final Color SKIN = new Color(0xF1, 0xC2, 0x7D);
        private static final Color HAIR = new Color(0x4E, 0x34, 0x2E);
        private static final Color OUTLINE = new Color(0x60, 0x60, 0x60);

        private final Role role;
        private final double scale;

        StaffFigure(Role role, double scale) {
            this.role = role;
            this.scale = scale;
        }

        void paintFigure(Graphics2D g) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.scale(scale, scale);
                double cx = BASE_WIDTH / 2.0;
                drawBody(g2, cx);
                drawHead(g2, cx);
                if (role == Role.NURSE) {
                    drawNurseCap(g2, cx);
                } else if (role == Role.RECEPTIONIST) {
                    drawHeadset(g2, cx);
                }
            } finally {
                g2.dispose();
            }
        }

        private void drawBody(Graphics2D g2, double cx) {
            RoundRectangle2D torso = new RoundRectangle2D.Double(cx - 32, 46, 64, 54, 28, 28);
            int x = (int) cx;

            switch (role) {
                case DOCTOR -> {
                    g2.setColor(Color.WHITE);
                    g2.fill(torso);
                    g2.setColor(OUTLINE);
                    g2.setStroke(new BasicStroke(1.5f));
                    g2.draw(torso);
                    g2.setColor(new Color(0x90, 0xCA, 0xF9));
                    g2.fillPolygon(new Polygon(new int[]{x - 9, x + 9, x}, new int[]{46, 46, 64}, 3));
                    g2.setColor(OUTLINE);
                    g2.draw(new Line2D.Double(cx, 64, cx, 100));

                    g2.setColor(new Color(0x37, 0x47, 0x4F));
                    g2.setStroke(new BasicStroke(2.5f));
                    g2.draw(new Arc2D.Double(cx - 13, 36, 26, 34, 180, 180, Arc2D.OPEN));
                    g2.draw(new Line2D.Double(cx + 13, 53, cx + 15, 66));
                    g2.fill(new Ellipse2D.Double(cx + 10, 66, 10, 10));
                }
                case NURSE -> {
                    g2.setColor(new Color(0x26, 0xA6, 0x9A));
                    g2.fill(torso);
                    g2.setColor(SKIN);
                    g2.fillPolygon(new Polygon(new int[]{x - 9, x + 9, x}, new int[]{46, 46, 60}, 3));
                    g2.setColor(new Color(0x00, 0x79, 0x6B));
                    g2.fill(new Rectangle2D.Double(cx + 10, 66, 12, 9));
                }
                case RECEPTIONIST -> {
                    g2.setColor(new Color(0x28, 0x35, 0x93));
                    g2.fill(torso);
                    g2.setColor(Color.WHITE);
                    g2.fillPolygon(new Polygon(new int[]{x - 10, x + 10, x}, new int[]{46, 46, 68}, 3));
                    g2.setColor(new Color(0xC6, 0x28, 0x28));
                    g2.fillPolygon(new Polygon(
                            new int[]{x - 3, x + 3, x + 4, x, x - 4},
                            new int[]{48, 48, 62, 67, 62}, 5));
                }
            }
        }

        private void drawHead(Graphics2D g2, double cx) {
            g2.setColor(SKIN);
            g2.fill(new Ellipse2D.Double(cx - 15, 13, 30, 30));
            g2.setColor(HAIR);
            g2.fill(new Arc2D.Double(cx - 15, 13, 30, 22, 0, 180, Arc2D.CHORD));

            g2.setColor(Color.BLACK);
            g2.fill(new Ellipse2D.Double(cx - 7, 27, 3.5, 3.5));
            g2.fill(new Ellipse2D.Double(cx + 3.5, 27, 3.5, 3.5));
            g2.setStroke(new BasicStroke(1.5f));
            g2.draw(new Arc2D.Double(cx - 5, 30, 10, 7, 200, 140, Arc2D.OPEN));
        }

        private void drawNurseCap(Graphics2D g2, double cx) {
            RoundRectangle2D cap = new RoundRectangle2D.Double(cx - 14, 6, 28, 12, 6, 6);
            g2.setColor(Color.WHITE);
            g2.fill(cap);
            g2.setColor(OUTLINE);
            g2.setStroke(new BasicStroke(1f));
            g2.draw(cap);
            g2.setColor(new Color(0xD3, 0x2F, 0x2F));
            g2.fill(new Rectangle2D.Double(cx - 1.5, 8, 3, 8));
            g2.fill(new Rectangle2D.Double(cx - 4, 10.5, 8, 3));
        }

        private void drawHeadset(Graphics2D g2, double cx) {
            g2.setColor(new Color(0x21, 0x21, 0x21));
            g2.setStroke(new BasicStroke(3f));
            g2.draw(new Arc2D.Double(cx - 17, 10, 34, 34, 0, 180, Arc2D.OPEN));
            g2.fill(new RoundRectangle2D.Double(cx - 20, 24, 6, 10, 3, 3));
            g2.fill(new RoundRectangle2D.Double(cx + 14, 24, 6, 10, 3, 3));
            g2.setStroke(new BasicStroke(2f));
            g2.draw(new Line2D.Double(cx + 15, 33, cx + 6, 38));
            g2.fill(new Ellipse2D.Double(cx + 3, 36, 5, 5));
        }
    }
}
