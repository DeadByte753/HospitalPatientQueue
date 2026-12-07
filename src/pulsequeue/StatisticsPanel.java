package pulsequeue;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridLayout;

/** Four tiles: Total Registered, Waiting, Served and how many High priority patients are waiting. */
@SuppressWarnings("serial")
public final class StatisticsPanel extends JPanel {
    private final JLabel totalValue = valueLabel();
    private final JLabel waitingValue = valueLabel();
    private final JLabel servedValue = valueLabel();
    private final JLabel highValue = valueLabel();

    public StatisticsPanel() {
        super(new GridLayout(2, 2, 14, 12));
        setOpaque(false);
        add(createTile("Total Registered", totalValue, Theme.BLUE, NavIcon.Glyph.PEOPLE));
        add(createTile("Waiting", waitingValue, Priority.MEDIUM.getColor(), NavIcon.Glyph.WAITING));
        add(createTile("Served", servedValue, Priority.LOW.getColor(), NavIcon.Glyph.SERVED));
        add(createTile("High priority", highValue, Priority.HIGH.getColor(), NavIcon.Glyph.ALERT));
    }

    private static JLabel valueLabel() {
        JLabel value = Theme.roomy(new JLabel("0"));
        value.setFont(Theme.font(Font.BOLD, 22f));
        value.setForeground(Theme.TEXT);
        value.setAlignmentX(Component.LEFT_ALIGNMENT);
        return value;
    }

    private static JPanel createTile(String title, JLabel value, Color color, NavIcon.Glyph glyph) {
        Surface tile = new Surface(new BorderLayout(12, 0));
        tile.setBorder(BorderFactory.createEmptyBorder(10, 14, 10 + Surface.SHADOW, 14));

        JLabel icon = new JLabel(NavIcon.badge(glyph, color, 38));

        JLabel titleLabel = Theme.roomy(new JLabel(title));
        titleLabel.setFont(Theme.font(Font.PLAIN, 12.5f));
        titleLabel.setForeground(Theme.TEXT_MUTED);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(Box.createVerticalGlue());
        text.add(titleLabel);
        text.add(value);
        text.add(Box.createVerticalGlue());

        tile.add(icon, BorderLayout.WEST);
        tile.add(text, BorderLayout.CENTER);
        return tile;
    }

    public void update(int waiting, int served, int highWaiting) {
        totalValue.setText(String.valueOf(waiting + served));
        waitingValue.setText(String.valueOf(waiting));
        servedValue.setText(String.valueOf(served));
        highValue.setText(String.valueOf(highWaiting));
        highValue.setForeground(highWaiting > 0 ? Theme.deep(Priority.HIGH.getColor()) : Theme.TEXT);
    }
}
