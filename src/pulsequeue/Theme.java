package pulsequeue;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.util.Arrays;
import java.util.List;

/** Shared colors and fonts, so every screen uses the same look. */
final class Theme {
    static final Color SIDEBAR = new Color(0x0F, 0x17, 0x2A);
    static final Color SIDEBAR_HOVER = new Color(0x1E, 0x29, 0x3B);
    static final Color SIDEBAR_LINE = new Color(0x23, 0x30, 0x45);
    static final Color SIDEBAR_TEXT = new Color(0xE2, 0xE8, 0xF0);
    static final Color SIDEBAR_MUTED = new Color(0x94, 0xA3, 0xB8);

    static final Color PAGE = new Color(0xF1, 0xF5, 0xF9);
    static final Color SURFACE = Color.WHITE;
    static final Color BORDER = new Color(0xE2, 0xE8, 0xF0);
    static final Color TEXT = new Color(0x0F, 0x17, 0x2A);
    static final Color TEXT_MUTED = new Color(0x64, 0x74, 0x8B);
    static final Color TEXT_SOFT = new Color(0x94, 0xA3, 0xB8);

    static final Color ACCENT = new Color(0x0D, 0x94, 0x88);
    static final Color ACCENT_DARK = new Color(0x0F, 0x76, 0x6E);
    static final Color ACCENT_SOFT = new Color(0xE6, 0xF6, 0xF4);
    static final Color BLUE = new Color(0x15, 0x65, 0xC0);
    static final Color DANGER = new Color(0xDC, 0x26, 0x26);
    static final Color DANGER_SOFT = new Color(0xFE, 0xF2, 0xF2);

    private static final String FAMILY = pickFamily();

    private Theme() {
    }

    static Font font(int style, float size) {
        return new Font(FAMILY, style, Math.round(size)).deriveFont(size);
    }

    /** Mixes two colors: amount 0 gives a, amount 1 gives b. */
    static Color blend(Color a, Color b, double amount) {
        double k = 1 - amount;
        return new Color(
                (int) Math.round(a.getRed() * k + b.getRed() * amount),
                (int) Math.round(a.getGreen() * k + b.getGreen() * amount),
                (int) Math.round(a.getBlue() * k + b.getBlue() * amount));
    }

    static Color alpha(Color c, int alpha) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), alpha);
    }

    /** A pale version of a color, used for badges and tinted backgrounds. */
    static Color tint(Color c) {
        return blend(c, Color.WHITE, 0.86);
    }

    /** A darker version of a color, readable as text on its tint. */
    static Color deep(Color c) {
        return blend(c, Color.BLACK, 0.18);
    }

    /**
     * Adds a few pixels of room after large text. On scaled displays (such as 125%) text can be
     * drawn slightly wider than it was measured, which would cut off the last letter.
     */
    static <T extends JComponent> T roomy(T component) {
        component.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 6));
        return component;
    }

    static void smooth(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    }

    /** Makes standard Swing parts (message boxes, inputs) use the same font. */
    static void install() {
        FontUIResource base = new FontUIResource(font(Font.PLAIN, 13f));
        for (String key : List.of("Label.font", "Button.font", "TextField.font", "ComboBox.font",
                "OptionPane.messageFont", "OptionPane.buttonFont", "Table.font", "TableHeader.font",
                "ToolTip.font", "List.font", "TextArea.font")) {
            UIManager.put(key, base);
        }
    }

    private static String pickFamily() {
        try {
            List<String> names = Arrays.asList(
                    GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
            for (String wanted : List.of("Segoe UI", "Inter", "Helvetica Neue", "Arial")) {
                if (names.contains(wanted)) {
                    return wanted;
                }
            }
        } catch (RuntimeException ignored) {
        }
        return Font.SANS_SERIF;
    }
}
