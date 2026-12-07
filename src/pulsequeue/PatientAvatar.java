package pulsequeue;

import javax.swing.Icon;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;

/** A round avatar with the patient's initials, tinted with their priority color. */
public class PatientAvatar implements Icon {
    private static final int DEFAULT_SIZE = 30;

    private final String initials;
    private final Color color;
    private final int size;

    public PatientAvatar(Patient patient) {
        this(patient, DEFAULT_SIZE);
    }

    public PatientAvatar(Patient patient, int size) {
        this.initials = initialsOf(patient.getName());
        this.color = patient.getPriority().getColor();
        this.size = size;
    }

    static String initialsOf(String name) {
        String[] words = name.trim().split("\\s+");
        if (words.length == 0 || words[0].isEmpty()) {
            return "?";
        }
        String first = words[0].substring(0, 1);
        String last = words.length > 1 ? words[words.length - 1].substring(0, 1) : "";
        return (first + last).toUpperCase();
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            Theme.smooth(g2);
            g2.setColor(Theme.tint(color));
            g2.fill(new Ellipse2D.Double(x, y, size, size));

            g2.setColor(Theme.deep(color));
            g2.setFont(Theme.font(Font.BOLD, size * 0.38f));
            FontMetrics fm = g2.getFontMetrics();
            int textX = x + (size - fm.stringWidth(initials)) / 2;
            int textY = y + (size - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(initials, textX, textY);
        } finally {
            g2.dispose();
        }
    }

    @Override
    public int getIconWidth() {
        return size;
    }

    @Override
    public int getIconHeight() {
        return size;
    }
}
