package pulsequeue;

import javax.swing.BorderFactory;
import javax.swing.ButtonModel;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.SwingConstants;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.geom.RoundRectangle2D;

/** A rounded button with hover, pressed, focus and disabled states, drawn in code. */
@SuppressWarnings("serial")
final class StyledButton extends JButton {
    static final Color BLUE = Theme.BLUE;
    static final Color GREEN = new Color(0x2E, 0x7D, 0x32);
    static final Color RED = Theme.DANGER;

    private static final int ARC = 10;
    private static final int ICON_GAP = 8;

    private final Color fill;
    private final Color hover;
    private final Color pressed;
    private final Color outline;

    private StyledButton(String text, Color fill, Color hover, Color pressed, Color outline, Color textColor) {
        super(text);
        this.fill = fill;
        this.hover = hover;
        this.pressed = pressed;
        this.outline = outline;
        setForeground(textColor);
        setFont(Theme.font(Font.BOLD, 13f));
        setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 16));
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    /** A solid button in the given color with white text. */
    static StyledButton filled(String text, Color color) {
        return new StyledButton(text, color, Theme.blend(color, Color.WHITE, 0.12),
                Theme.blend(color, Color.BLACK, 0.15), null, Color.WHITE);
    }

    /** A white button with a colored border and colored text. */
    static StyledButton outlined(String text, Color color) {
        return new StyledButton(text, Color.WHITE, Theme.blend(Color.WHITE, color, 0.06),
                Theme.blend(Color.WHITE, color, 0.12), Theme.blend(color, Color.WHITE, 0.55), color);
    }

    /** The main action on a screen, in the accent color. */
    static StyledButton primary(String text) {
        return filled(text, Theme.ACCENT);
    }

    /** A white button for use on dark or colored backgrounds. */
    static StyledButton light(String text, Color textColor) {
        return new StyledButton(text, Color.WHITE, Theme.blend(Color.WHITE, textColor, 0.07),
                Theme.blend(Color.WHITE, textColor, 0.14), null, textColor);
    }

    StyledButton withIcon(Icon icon) {
        setIcon(icon);
        return this;
    }

    StyledButton withIconAfterText(Icon icon) {
        setIcon(icon);
        setHorizontalTextPosition(SwingConstants.LEFT);
        return this;
    }

    @Override
    public Dimension getPreferredSize() {
        if (isPreferredSizeSet()) {
            return super.getPreferredSize();
        }
        FontMetrics fm = getFontMetrics(getFont());
        Insets in = getInsets();
        Icon icon = getIcon();
        int iconWidth = icon == null ? 0 : icon.getIconWidth() + ICON_GAP;
        int iconHeight = icon == null ? 0 : icon.getIconHeight();
        int width = in.left + iconWidth + fm.stringWidth(getText()) + in.right;
        int height = in.top + Math.max(fm.getHeight(), iconHeight) + in.bottom;
        return new Dimension(width, height);
    }

    @Override
    public Dimension getMaximumSize() {
        return getPreferredSize();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            Theme.smooth(g2);
            if (!isEnabled()) {
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.45f));
            }
            ButtonModel model = getModel();
            Color background = fill;
            if (isEnabled() && model.isPressed()) {
                background = pressed;
            } else if (isEnabled() && model.isRollover()) {
                background = hover;
            }
            RoundRectangle2D shape = new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 1, getHeight() - 1, ARC, ARC);
            g2.setColor(background);
            g2.fill(shape);
            if (outline != null) {
                g2.setColor(outline);
                g2.setStroke(new BasicStroke(1.2f));
                g2.draw(shape);
            }
            if (isFocusOwner()) {
                g2.setColor(Theme.alpha(Theme.ACCENT, 150));
                g2.setStroke(new BasicStroke(2f));
                g2.draw(new RoundRectangle2D.Double(2, 2, getWidth() - 4, getHeight() - 4, ARC - 2, ARC - 2));
            }
            paintContent(g2);
        } finally {
            g2.dispose();
        }
    }

    private void paintContent(Graphics2D g2) {
        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        Icon icon = getIcon();
        String text = getText();
        int textWidth = fm.stringWidth(text);
        int iconWidth = icon == null ? 0 : icon.getIconWidth();
        int gap = icon == null || text.isEmpty() ? 0 : ICON_GAP;
        int total = textWidth + iconWidth + gap;
        int x = (getWidth() - total) / 2;
        int baseline = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
        boolean iconFirst = getHorizontalTextPosition() != SwingConstants.LEFT;

        if (icon != null && iconFirst) {
            icon.paintIcon(this, g2, x, (getHeight() - icon.getIconHeight()) / 2);
            x += iconWidth + gap;
        }
        g2.setColor(getForeground());
        g2.drawString(text, x, baseline);
        if (icon != null && !iconFirst) {
            icon.paintIcon(this, g2, x + textWidth + gap, (getHeight() - icon.getIconHeight()) / 2);
        }
    }
}
