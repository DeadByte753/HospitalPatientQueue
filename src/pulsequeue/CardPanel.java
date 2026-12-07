package pulsequeue;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Font;

/** A white card with a title, a live count, a short description, a body and an optional footer. */
@SuppressWarnings("serial")
final class CardPanel extends Surface {
    private final Pill count = new Pill(Theme.ACCENT_SOFT, Theme.ACCENT_DARK);

    CardPanel(String title, String subtitle, JComponent body, JComponent footer) {
        super(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(16, 18, 16 + SHADOW, 18));

        JLabel titleLabel = Theme.roomy(new JLabel(title));
        titleLabel.setFont(Theme.font(Font.BOLD, 16f));
        titleLabel.setForeground(Theme.TEXT);

        count.setFont(Theme.font(Font.BOLD, 11.5f));
        count.setBorder(BorderFactory.createEmptyBorder(2, 9, 2, 9));
        count.setText("0");

        JPanel titleRow = new JPanel();
        titleRow.setOpaque(false);
        titleRow.setLayout(new BoxLayout(titleRow, BoxLayout.X_AXIS));
        titleRow.add(titleLabel);
        titleRow.add(Box.createHorizontalStrut(8));
        titleRow.add(count);
        titleRow.add(Box.createHorizontalGlue());
        titleRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setFont(Theme.font(Font.PLAIN, 12.5f));
        subtitleLabel.setForeground(Theme.TEXT_MUTED);
        subtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.add(titleRow);
        header.add(Box.createVerticalStrut(3));
        header.add(subtitleLabel);

        add(header, BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);
        if (footer != null) {
            footer.setOpaque(false);
            add(footer, BorderLayout.SOUTH);
        }
    }

    void setCount(int value) {
        count.setText(String.valueOf(value));
    }
}
