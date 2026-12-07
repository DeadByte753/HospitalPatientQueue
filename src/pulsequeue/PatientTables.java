package pulsequeue;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;

/** Builds and styles the waiting and served tables so both look the same. */
final class PatientTables {
    private static final int ROW_HEIGHT = 50;
    private static final int ID_COLUMN = 1;
    private static final int NAME_COLUMN = 3;
    private static final int PRIORITY_COLUMN = 4;

    private static final Color STRIPE_ROW = new Color(0xFA, 0xFB, 0xFD);
    private static final Color SELECTED_ROW = new Color(0xE0, 0xEC, 0xFF);
    private static final Color NEXT_ROW = Theme.ACCENT_SOFT;
    private static final Color GRID_LINE = new Color(0xEE, 0xF2, 0xF6);
    private static final Color HEADER_BACKGROUND = new Color(0xF8, 0xFA, 0xFC);

    private PatientTables() {
    }

    @SuppressWarnings("serial")
    static JTable createTable(AbstractTableModel model, String emptyTitle, String emptyHint, NavIcon.Glyph emptyGlyph) {
        return new JTable(model) {
            @Override
            public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
                Component cell = super.prepareRenderer(renderer, row, column);
                if (isRowSelected(row)) {
                    cell.setBackground(SELECTED_ROW);
                } else if (isNext(this, row)) {
                    cell.setBackground(NEXT_ROW);
                } else {
                    cell.setBackground(row % 2 == 0 ? Color.WHITE : STRIPE_ROW);
                }
                return cell;
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                try {
                    Theme.smooth(g2);
                    if (getRowCount() == 0) {
                        paintEmptyState(g2, this, emptyTitle, emptyHint, emptyGlyph);
                    } else if (isNext(this, 0)) {
                        Rectangle first = getCellRect(0, 0, true);
                        g2.setColor(Theme.ACCENT);
                        g2.fillRect(0, first.y, 3, first.height);
                    }
                } finally {
                    g2.dispose();
                }
            }
        };
    }

    private static boolean isNext(JTable table, int row) {
        return table.getModel() instanceof WaitingTableModel waiting
                && waiting.isNextRow(table.convertRowIndexToModel(row));
    }

    private static void paintEmptyState(Graphics2D g2, JTable table, String title, String hint, NavIcon.Glyph glyph) {
        Rectangle visible = table.getVisibleRect();
        int cx = visible.x + visible.width / 2;
        int top = visible.y + visible.height / 2 - 58;

        g2.setColor(Theme.PAGE);
        g2.fill(new Ellipse2D.Double(cx - 28, top, 56, 56));
        new NavIcon(glyph, Theme.TEXT_SOFT, 24).paintIcon(table, g2, cx - 12, top + 16);

        g2.setFont(Theme.font(Font.BOLD, 14f));
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(Theme.TEXT);
        g2.drawString(title, cx - fm.stringWidth(title) / 2, top + 56 + 26);

        g2.setFont(Theme.font(Font.PLAIN, 12.5f));
        fm = g2.getFontMetrics();
        g2.setColor(Theme.TEXT_MUTED);
        g2.drawString(hint, cx - fm.stringWidth(hint) / 2, top + 56 + 46);
    }

    /**
     * Styles a table. The ID, avatar and name are shown together in one "Patient" column,
     * and the status column is hidden when showStatus is false. The model keeps every column.
     */
    static void configureTable(JTable table, int avatarColumn, int statusColumn, boolean showStatus) {
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setDefaultRenderer(new HeaderRenderer());
        table.setRowHeight(ROW_HEIGHT);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(GRID_LINE);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFont(Theme.font(Font.PLAIN, 13f));
        table.setForeground(Theme.TEXT);
        table.setSelectionBackground(SELECTED_ROW);
        table.setSelectionForeground(Theme.TEXT);
        table.setBorder(null);
        table.setDefaultRenderer(Object.class, new TextRenderer(Theme.TEXT, Font.PLAIN, JLabel.LEFT));

        TableColumnModel columns = table.getColumnModel();
        TableColumn rank = columns.getColumn(0);
        TableColumn id = columns.getColumn(ID_COLUMN);
        TableColumn avatar = columns.getColumn(avatarColumn);
        TableColumn name = columns.getColumn(NAME_COLUMN);
        TableColumn priority = columns.getColumn(PRIORITY_COLUMN);
        TableColumn status = columns.getColumn(statusColumn);

        rank.setCellRenderer(new TextRenderer(Theme.TEXT_MUTED, Font.BOLD, JLabel.CENTER));
        rank.setMinWidth(48);
        rank.setMaxWidth(58);
        name.setHeaderValue("Patient");
        name.setCellRenderer(new PatientRenderer());
        name.setPreferredWidth(260);
        name.setMinWidth(110);
        priority.setCellRenderer(new PriorityRenderer());
        priority.setPreferredWidth(116);
        priority.setMinWidth(94);
        status.setCellRenderer(new StatusRenderer());
        status.setPreferredWidth(110);
        status.setMinWidth(96);

        table.removeColumn(id);
        table.removeColumn(avatar);
        if (!showStatus) {
            table.removeColumn(status);
        }
    }

    /** Puts a table in a borderless scroll pane with a thin modern scroll bar. */
    static JScrollPane wrap(JTable table) {
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setVerticalScrollBar(thinScrollBar(JScrollBar.VERTICAL));
        scroll.setHorizontalScrollBar(thinScrollBar(JScrollBar.HORIZONTAL));
        JPanel corner = new JPanel();
        corner.setBackground(HEADER_BACKGROUND);
        scroll.setCorner(JScrollPane.UPPER_RIGHT_CORNER, corner);
        return scroll;
    }

    static JScrollBar thinScrollBar(int orientation) {
        JScrollBar bar = new JScrollBar(orientation);
        bar.setUI(new ThinScrollBarUI());
        bar.setOpaque(true);
        bar.setBackground(Color.WHITE);
        bar.setUnitIncrement(16);
        bar.setPreferredSize(orientation == JScrollBar.VERTICAL ? new Dimension(10, 0) : new Dimension(0, 10));
        return bar;
    }

    @SuppressWarnings("serial")
    private static final class HeaderRenderer extends DefaultTableCellRenderer {
        HeaderRenderer() {
            setOpaque(true);
            setBackground(HEADER_BACKGROUND);
            setForeground(Theme.TEXT_MUTED);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                    BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            setText(value == null ? "" : value.toString().toUpperCase());
            setFont(Theme.font(Font.BOLD, 11.5f));
            boolean centered = column == 0 || table.getColumnModel().getColumn(column).getMaxWidth() <= 60;
            setHorizontalAlignment(centered ? JLabel.CENTER : JLabel.LEFT);
            return this;
        }
    }

    @SuppressWarnings("serial")
    private static final class TextRenderer extends DefaultTableCellRenderer {
        private final Color color;
        private final int style;

        TextRenderer(Color color, int style, int alignment) {
            this.color = color;
            this.style = style;
            setHorizontalAlignment(alignment);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
            setFont(table.getFont().deriveFont(style));
            setForeground(color);
            setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
            return this;
        }
    }

    /** Shows the avatar, the name in bold and the patient ID underneath, in one cell. */
    @SuppressWarnings("serial")
    private static final class PatientRenderer extends DefaultTableCellRenderer {
        private static final int AVATAR_SIZE = 32;
        private Patient patient;

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, "", isSelected, false, row, column);
            setBorder(null);
            patient = table.getModel() instanceof PatientRows rows
                    ? rows.patientAt(table.convertRowIndexToModel(row))
                    : null;
            setToolTipText(patient == null ? null : patient.getName() + " (" + patient.getId() + ")");
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (patient == null) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                Theme.smooth(g2);
                new PatientAvatar(patient, AVATAR_SIZE).paintIcon(this, g2, 12, (getHeight() - AVATAR_SIZE) / 2);

                int x = 12 + AVATAR_SIZE + 12;
                int room = getWidth() - x - 8;
                Font nameFont = Theme.font(Font.BOLD, 13f);
                Font idFont = Theme.font(Font.PLAIN, 11.5f);
                FontMetrics nameMetrics = g2.getFontMetrics(nameFont);
                FontMetrics idMetrics = g2.getFontMetrics(idFont);
                int top = (getHeight() - nameMetrics.getHeight() - idMetrics.getHeight()) / 2;

                g2.setFont(nameFont);
                g2.setColor(Theme.TEXT);
                g2.drawString(fit(patient.getName(), nameMetrics, room), x, top + nameMetrics.getAscent());
                g2.setFont(idFont);
                g2.setColor(Theme.TEXT_MUTED);
                g2.drawString(fit(patient.getId(), idMetrics, room), x,
                        top + nameMetrics.getHeight() + idMetrics.getAscent());
            } finally {
                g2.dispose();
            }
        }

        private static String fit(String text, FontMetrics fm, int room) {
            if (fm.stringWidth(text) <= room) {
                return text;
            }
            String dots = "...";
            int end = text.length();
            while (end > 0 && fm.stringWidth(text.substring(0, end) + dots) > room) {
                end--;
            }
            return text.substring(0, end) + dots;
        }
    }

    /** Draws a soft colored chip with a dot, such as "● High". */
    @SuppressWarnings("serial")
    private static final class PriorityRenderer extends DefaultTableCellRenderer {
        private static final int CHIP_HEIGHT = 24;
        private Priority priority;

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, "", isSelected, false, row, column);
            priority = value instanceof Priority p ? p : null;
            setToolTipText(priority == null ? null : priority.getLabel() + " priority");
            setBorder(null);
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (priority != null) {
                paintChip((Graphics2D) g, this, priority.getLabel(), priority.getColor(), 10, CHIP_HEIGHT);
            }
        }
    }

    /** Shows "Next" as a solid accent chip, and Waiting or Served as a dot with text. */
    @SuppressWarnings("serial")
    private static final class StatusRenderer extends DefaultTableCellRenderer {
        private String status = "";

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, "", isSelected, false, row, column);
            status = value == null ? "" : value.toString();
            setBorder(null);
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                Theme.smooth(g2);
                if (status.equals("Next")) {
                    g2.setFont(Theme.font(Font.BOLD, 11.5f));
                    FontMetrics fm = g2.getFontMetrics();
                    int width = fm.stringWidth(status) + 22;
                    int y = (getHeight() - 24) / 2;
                    g2.setColor(Theme.ACCENT);
                    g2.fill(new RoundRectangle2D.Double(10, y, width, 24, 24, 24));
                    g2.setColor(Color.WHITE);
                    g2.drawString(status, 21, y + (24 - fm.getHeight()) / 2 + fm.getAscent());
                    return;
                }
                Color dot = status.equals("Served") ? Priority.LOW.getColor() : Theme.TEXT_SOFT;
                Color text = status.equals("Served") ? Theme.deep(Priority.LOW.getColor()) : Theme.TEXT_MUTED;
                g2.setColor(dot);
                g2.fill(new Ellipse2D.Double(12, getHeight() / 2.0 - 3.5, 7, 7));
                g2.setFont(Theme.font(Font.PLAIN, 13f));
                FontMetrics fm = g2.getFontMetrics();
                g2.setColor(text);
                g2.drawString(status, 26, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
            } finally {
                g2.dispose();
            }
        }
    }

    /** Paints a tinted rounded chip with a colored dot and label. Also used outside the tables. */
    static void paintChip(Graphics2D g, JComponent c, String label, Color color, int x, int height) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            Theme.smooth(g2);
            g2.setFont(Theme.font(Font.BOLD, 12f));
            FontMetrics fm = g2.getFontMetrics();
            int width = fm.stringWidth(label) + 34;
            int y = (c.getHeight() - height) / 2;
            g2.setColor(Theme.tint(color));
            g2.fill(new RoundRectangle2D.Double(x, y, width, height, height, height));
            g2.setColor(color);
            g2.fill(new Ellipse2D.Double(x + 10, y + height / 2.0 - 3.5, 7, 7));
            g2.setColor(Theme.deep(color));
            g2.drawString(label, x + 22, y + (height - fm.getHeight()) / 2 + fm.getAscent());
        } finally {
            g2.dispose();
        }
    }

    /** A slim rounded scroll bar without arrow buttons. */
    private static final class ThinScrollBarUI extends BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            thumbColor = new Color(0xCB, 0xD5, 0xE1);
            trackColor = Color.WHITE;
        }

        @Override
        protected JButton createDecreaseButton(int orientation) {
            return zeroButton();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return zeroButton();
        }

        private static JButton zeroButton() {
            JButton button = new JButton();
            Dimension zero = new Dimension(0, 0);
            button.setPreferredSize(zero);
            button.setMinimumSize(zero);
            button.setMaximumSize(zero);
            return button;
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle bounds) {
            g.setColor(trackColor);
            g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle bounds) {
            if (bounds.isEmpty() || !scrollbar.isEnabled()) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                Theme.smooth(g2);
                g2.setColor(isThumbRollover() ? new Color(0x94, 0xA3, 0xB8) : thumbColor);
                g2.fill(new RoundRectangle2D.Double(bounds.x + 2, bounds.y + 2,
                        bounds.width - 4, bounds.height - 4, 8, 8));
            } finally {
                g2.dispose();
            }
        }
    }
}
