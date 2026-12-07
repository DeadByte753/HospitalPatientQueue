package pulsequeue;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;

/** The dark panel on the left of the dashboard: logo, actions, care team and Exit. */
@SuppressWarnings("serial")
final class Sidebar extends JPanel {
    static final int WIDTH = 252;

    private final JPanel nav = new JPanel();

    Sidebar(JComponent team, Runnable onExit) {
        super(new BorderLayout());
        setBackground(Theme.SIDEBAR);
        setOpaque(true);
        setPreferredSize(new Dimension(WIDTH, 0));
        setBorder(BorderFactory.createEmptyBorder(20, 14, 16, 14));

        nav.setOpaque(false);
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        nav.add(createBrand());
        nav.add(Box.createVerticalStrut(22));
        add(nav, BorderLayout.NORTH);

        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        team.setAlignmentX(Component.LEFT_ALIGNMENT);
        bottom.add(team);
        bottom.add(Box.createVerticalStrut(12));
        bottom.add(createDivider());
        bottom.add(Box.createVerticalStrut(10));
        SidebarButton exit = new SidebarButton("Exit", NavIcon.Glyph.EXIT, SidebarButton.Style.DANGER);
        exit.addActionListener(e -> onExit.run());
        bottom.add(exit);
        add(bottom, BorderLayout.SOUTH);
    }

    void addSection(String title) {
        JLabel label = new JLabel(title);
        label.setFont(Theme.font(Font.BOLD, 11f));
        label.setForeground(Theme.SIDEBAR_MUTED);
        label.setBorder(BorderFactory.createEmptyBorder(14, 10, 6, 0));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        nav.add(label);
    }

    SidebarButton addPrimary(String text, NavIcon.Glyph glyph, Runnable action) {
        return add(new SidebarButton(text, glyph, SidebarButton.Style.PRIMARY), action);
    }

    SidebarButton addItem(String text, NavIcon.Glyph glyph, Runnable action) {
        return add(new SidebarButton(text, glyph, SidebarButton.Style.ITEM), action);
    }

    private SidebarButton add(SidebarButton button, Runnable action) {
        button.addActionListener(e -> action.run());
        nav.add(button);
        nav.add(Box.createVerticalStrut(3));
        return button;
    }

    private static JComponent createBrand() {
        JLabel logo = new JLabel(PulseLogo.icon(38));

        JLabel name = Theme.roomy(new JLabel("PulseQueue"));
        name.setFont(Theme.font(Font.BOLD, 18f));
        name.setForeground(java.awt.Color.WHITE);

        JLabel tagline = new JLabel("Triage console");
        tagline.setFont(Theme.font(Font.PLAIN, 12f));
        tagline.setForeground(Theme.SIDEBAR_MUTED);

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(name);
        text.add(tagline);

        JPanel brand = new JPanel(new BorderLayout(12, 0));
        brand.setOpaque(false);
        brand.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 0));
        brand.add(logo, BorderLayout.WEST);
        brand.add(text, BorderLayout.CENTER);
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        brand.setMaximumSize(new Dimension(Integer.MAX_VALUE, brand.getPreferredSize().height));
        return brand;
    }

    private static JComponent createDivider() {
        JPanel line = new JPanel();
        line.setBackground(Theme.SIDEBAR_LINE);
        line.setAlignmentX(Component.LEFT_ALIGNMENT);
        line.setPreferredSize(new Dimension(10, 1));
        line.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return line;
    }
}
