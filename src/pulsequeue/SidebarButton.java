package pulsequeue;

import javax.swing.ButtonModel;
import javax.swing.JButton;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.RoundRectangle2D;

/** A full-width button in the dark sidebar, with an icon on the left. */
@SuppressWarnings("serial")
final class SidebarButton extends JButton {
    enum Style { PRIMARY, ITEM, DANGER }

    private static final int HEIGHT = 38;
    private static final int ARC = 10;
    private static final Color DANGER_TEXT = new Color(0xFC, 0xA5, 0xA5);
    private static final Color DANGER_HOVER = new Color(0x3F, 0x1D, 0x26);

    private final NavIcon.Glyph glyph;
    private final Style style;

    SidebarButton(String text, NavIcon.Glyph glyph, Style style) {
        super(text);
        this.glyph = glyph;
        this.style = style;
        setFont(Theme.font(style == Style.PRIMARY ? Font.BOLD : Font.PLAIN, 13.5f));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setAlignmentX(Component.LEFT_ALIGNMENT);
        setPreferredSize(new Dimension(200, HEIGHT));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, HEIGHT));
        setMinimumSize(new Dimension(100, HEIGHT));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            Theme.smooth(g2);
            if (!isEnabled()) {
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.4f));
            }
            ButtonModel model = getModel();
            boolean hot = isEnabled() && model.isRollover();
            boolean down = isEnabled() && model.isPressed();
            RoundRectangle2D shape = new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), ARC, ARC);

            Color background = switch (style) {
                case PRIMARY -> down ? Theme.ACCENT_DARK : hot ? Theme.blend(Theme.ACCENT, Color.WHITE, 0.1) : Theme.ACCENT;
                case ITEM -> down ? Theme.blend(Theme.SIDEBAR_HOVER, Color.WHITE, 0.06) : hot ? Theme.SIDEBAR_HOVER : null;
                case DANGER -> down || hot ? DANGER_HOVER : null;
            };
            if (background != null) {
                g2.setColor(background);
                g2.fill(shape);
            }
            if (isFocusOwner()) {
                g2.setColor(Theme.alpha(Theme.ACCENT, 200));
                g2.setStroke(new BasicStroke(1.6f));
                g2.draw(new RoundRectangle2D.Double(1, 1, getWidth() - 2, getHeight() - 2, ARC, ARC));
            }

            Color textColor = switch (style) {
                case PRIMARY -> Color.WHITE;
                case ITEM -> hot ? Color.WHITE : Theme.SIDEBAR_TEXT;
                case DANGER -> DANGER_TEXT;
            };
            Color iconColor = switch (style) {
                case PRIMARY -> Color.WHITE;
                case ITEM -> hot ? Color.WHITE : Theme.SIDEBAR_MUTED;
                case DANGER -> DANGER_TEXT;
            };

            int iconSize = 18;
            new NavIcon(glyph, iconColor, iconSize).paintIcon(this, g2, 12, (getHeight() - iconSize) / 2);

            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(textColor);
            g2.drawString(getText(), 12 + iconSize + 12, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
        } finally {
            g2.dispose();
        }
    }
}
