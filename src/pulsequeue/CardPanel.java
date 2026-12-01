package pulsequeue;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

@SuppressWarnings("serial")
final class CardPanel extends JPanel {
    static final Color PAGE_BACKGROUND = new Color(0xEE, 0xF1, 0xF5);

    private static final int ARC = 16;
    private static final int PADDING = 12;
    private static final Color BORDER = new Color(0xDD, 0xE2, 0xE8);
    private static final Color HEADING = new Color(0x1F, 0x29, 0x37);
    private static final Color SUBTITLE = new Color(0x6B, 0x72, 0x80);

    private final JLabel heading = new JLabel();

    CardPanel(String subtitle, JComponent body, JComponent footer) {
        super(new BorderLayout(0, 8));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));

        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 16f));
        heading.setForeground(HEADING);

        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setFont(subtitleLabel.getFont().deriveFont(12f));
        subtitleLabel.setForeground(SUBTITLE);

        JPanel header = new JPanel(new BorderLayout(10, 0));
        header.setOpaque(false);
        header.add(heading, BorderLayout.WEST);
        header.add(subtitleLabel, BorderLayout.CENTER);

        add(header, BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);
        if (footer != null) {
            footer.setOpaque(false);
            add(footer, BorderLayout.SOUTH);
        }
    }

    void setHeading(String text) {
        heading.setText(text);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            RoundRectangle2D shape = new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 1.5, getHeight() - 1.5, ARC, ARC);
            g2.setColor(Color.WHITE);
            g2.fill(shape);
            g2.setColor(BORDER);
            g2.setStroke(new BasicStroke(1f));
            g2.draw(shape);
        } finally {
            g2.dispose();
        }
    }
}
