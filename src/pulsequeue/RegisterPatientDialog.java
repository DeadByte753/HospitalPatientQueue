package pulsequeue;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.border.AbstractBorder;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Window;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** The "Register patient" window: ID, full name and a priority picked from three cards. */
@SuppressWarnings("serial")
final class RegisterPatientDialog extends JDialog {
    private final PatientQueue queue;
    private final Consumer<Patient> onRegistered;
    private final JTextField idField = createField();
    private final JTextField nameField = createField();
    private final List<PriorityOption> options = new ArrayList<>();
    private final JPanel errorBox = new JPanel();
    private Priority selected;

    private RegisterPatientDialog(Window owner, PatientQueue queue, Consumer<Patient> onRegistered) {
        super(owner, "Register Patient", ModalityType.APPLICATION_MODAL);
        this.queue = queue;
        this.onRegistered = onRegistered;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel content = new JPanel();
        content.setBackground(Color.WHITE);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(BorderFactory.createEmptyBorder(24, 26, 22, 26));

        JLabel title = Theme.roomy(new JLabel("Register patient"));
        title.setFont(Theme.font(Font.BOLD, 20f));
        title.setForeground(Theme.TEXT);
        JLabel subtitle = new JLabel("Add a patient to the triage queue. The most urgent is served first.");
        subtitle.setFont(Theme.font(Font.PLAIN, 13f));
        subtitle.setForeground(Theme.TEXT_MUTED);

        errorBox.setLayout(new BoxLayout(errorBox, BoxLayout.Y_AXIS));
        errorBox.setBackground(Theme.DANGER_SOFT);
        errorBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 3, 0, 0, Theme.DANGER),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        errorBox.setVisible(false);

        JPanel priorityRow = new JPanel(new GridLayout(1, 3, 10, 0));
        priorityRow.setOpaque(false);
        for (Priority priority : Priority.values()) {
            PriorityOption option = new PriorityOption(priority);
            options.add(option);
            priorityRow.add(option);
        }

        StyledButton cancel = StyledButton.outlined("Cancel", Theme.TEXT_MUTED);
        cancel.addActionListener(e -> dispose());
        StyledButton register = StyledButton.primary("Register Patient")
                .withIcon(new NavIcon(NavIcon.Glyph.PLUS, Color.WHITE, 16));
        register.addActionListener(e -> submit());

        JPanel buttons = new JPanel();
        buttons.setOpaque(false);
        buttons.setLayout(new BoxLayout(buttons, BoxLayout.X_AXIS));
        buttons.add(Box.createHorizontalGlue());
        buttons.add(cancel);
        buttons.add(Box.createHorizontalStrut(10));
        buttons.add(register);

        addLeft(content, title);
        content.add(Box.createVerticalStrut(4));
        addLeft(content, subtitle);
        content.add(Box.createVerticalStrut(18));
        addLeft(content, errorBox);
        addLeft(content, fieldBlock("Patient ID", idField, "A unique code, for example P-1007"));
        content.add(Box.createVerticalStrut(14));
        addLeft(content, fieldBlock("Full name", nameField, null));
        content.add(Box.createVerticalStrut(14));
        addLeft(content, label("Priority"));
        content.add(Box.createVerticalStrut(6));
        addLeft(content, priorityRow);
        content.add(Box.createVerticalStrut(22));
        addLeft(content, buttons);

        setContentPane(content);
        getRootPane().setDefaultButton(register);
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    /** Opens the dialog. onRegistered runs with the new patient after a successful registration. */
    static void show(Component parent, PatientQueue queue, Consumer<Patient> onRegistered) {
        Window owner = parent instanceof Window w ? w : SwingUtilities.getWindowAncestor(parent);
        new RegisterPatientDialog(owner, queue, onRegistered).setVisible(true);
    }

    private void submit() {
        List<String> errors = queue.validateRegistration(idField.getText(), nameField.getText(), selected);
        if (!errors.isEmpty()) {
            showErrors(errors);
            return;
        }
        Patient patient = queue.admit(idField.getText(), nameField.getText(), selected);
        dispose();
        onRegistered.accept(patient);
    }

    private void showErrors(List<String> errors) {
        errorBox.removeAll();
        JLabel heading = new JLabel("Please fix the following:");
        heading.setFont(Theme.font(Font.BOLD, 12.5f));
        heading.setForeground(Theme.DANGER);
        errorBox.add(heading);
        for (String error : errors) {
            JLabel line = new JLabel("•  " + error);
            line.setFont(Theme.font(Font.PLAIN, 12.5f));
            line.setForeground(Theme.deep(Theme.DANGER));
            line.setBorder(BorderFactory.createEmptyBorder(3, 0, 0, 0));
            errorBox.add(line);
        }
        errorBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, errorBox.getPreferredSize().height));
        if (!errorBox.isVisible()) {
            errorBox.setVisible(true);
            java.awt.Container content = getContentPane();
            int index = content.getComponentZOrder(errorBox);
            content.add(Box.createVerticalStrut(14), index + 1);
        }
        pack();
        if (idField.getText().isBlank() || errors.stream().anyMatch(e -> e.contains("ID"))) {
            idField.requestFocusInWindow();
        } else if (nameField.getText().isBlank()) {
            nameField.requestFocusInWindow();
        }
    }

    private void select(Priority priority) {
        selected = priority;
        options.forEach(Component::repaint);
    }

    private static void addLeft(JPanel parent, JComponent child) {
        child.setAlignmentX(Component.LEFT_ALIGNMENT);
        parent.add(child);
    }

    private static JLabel label(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.font(Font.BOLD, 12.5f));
        label.setForeground(Theme.TEXT);
        return label;
    }

    private static JPanel fieldBlock(String title, JTextField field, String hint) {
        JPanel block = new JPanel();
        block.setOpaque(false);
        block.setLayout(new BoxLayout(block, BoxLayout.Y_AXIS));
        addLeft(block, label(title));
        block.add(Box.createVerticalStrut(6));
        addLeft(block, field);
        if (hint != null) {
            JLabel hintLabel = new JLabel(hint);
            hintLabel.setFont(Theme.font(Font.PLAIN, 11.5f));
            hintLabel.setForeground(Theme.TEXT_SOFT);
            hintLabel.setBorder(BorderFactory.createEmptyBorder(5, 2, 0, 0));
            addLeft(block, hintLabel);
        }
        return block;
    }

    private static JTextField createField() {
        JTextField field = new JTextField(24);
        field.setFont(Theme.font(Font.PLAIN, 14f));
        field.setForeground(Theme.TEXT);
        field.setBackground(Color.WHITE);
        field.setCaretColor(Theme.ACCENT_DARK);
        field.setBorder(new RoundedFieldBorder());
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, field.getPreferredSize().height));
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                field.repaint();
            }
        });
        return field;
    }

    /** A rounded outline that turns the accent color while the field has focus. */
    private static final class RoundedFieldBorder extends AbstractBorder {
        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                Theme.smooth(g2);
                boolean focused = c.hasFocus();
                g2.setColor(focused ? Theme.ACCENT : Theme.BORDER.darker());
                g2.setStroke(new BasicStroke(focused ? 1.8f : 1f));
                g2.draw(new RoundRectangle2D.Double(x + 1, y + 1, width - 2, height - 2, 10, 10));
            } finally {
                g2.dispose();
            }
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(9, 12, 9, 12);
        }

        @Override
        public Insets getBorderInsets(Component c, Insets insets) {
            insets.set(9, 12, 9, 12);
            return insets;
        }
    }

    /** One of the three priority cards. Click it, or focus it and press Space, to choose it. */
    private final class PriorityOption extends JComponent {
        private final Priority priority;

        PriorityOption(Priority priority) {
            this.priority = priority;
            setPreferredSize(new Dimension(146, 64));
            setFocusable(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setToolTipText(priority.getLabel() + " priority");
            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    select(priority);
                    requestFocusInWindow();
                }
            });
            addKeyListener(new KeyAdapter() {
                @Override
                public void keyPressed(KeyEvent e) {
                    if (e.getKeyCode() == KeyEvent.VK_SPACE) {
                        select(priority);
                    }
                }
            });
            addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    repaint();
                }

                @Override
                public void focusLost(FocusEvent e) {
                    repaint();
                }
            });
        }

        private String hint() {
            return switch (priority) {
                case HIGH -> "Critical, seen first";
                case MEDIUM -> "Urgent, seen next";
                case LOW -> "Stable, can wait";
            };
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                Theme.smooth(g2);
                Color color = priority.getColor();
                boolean chosen = selected == priority;
                RoundRectangle2D shape = new RoundRectangle2D.Double(1, 1, getWidth() - 2, getHeight() - 2, 12, 12);
                g2.setColor(chosen ? Theme.blend(color, Color.WHITE, 0.9) : Color.WHITE);
                g2.fill(shape);
                g2.setColor(chosen ? color : isFocusOwner() ? Theme.ACCENT : Theme.BORDER.darker());
                g2.setStroke(new BasicStroke(chosen || isFocusOwner() ? 2f : 1f));
                g2.draw(shape);

                g2.setColor(color);
                g2.fill(new Ellipse2D.Double(14, 15, 10, 10));
                g2.setFont(Theme.font(Font.BOLD, 14f));
                FontMetrics fm = g2.getFontMetrics();
                g2.setColor(chosen ? Theme.deep(color) : Theme.TEXT);
                g2.drawString(priority.getLabel(), 31, 15 + 5 - fm.getHeight() / 2 + fm.getAscent());

                g2.setFont(Theme.font(Font.PLAIN, 11.5f));
                g2.setColor(Theme.TEXT_MUTED);
                g2.drawString(hint(), 14, 48);
            } finally {
                g2.dispose();
            }
        }
    }
}
