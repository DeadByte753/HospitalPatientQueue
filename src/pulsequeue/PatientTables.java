package pulsequeue;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumnModel;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

final class PatientTables {
    private static final int PRIORITY_COLUMN = 4;
    private static final int ROW_HEIGHT = 34;
    private static final int PRIORITY_MIN_WIDTH = 82;
    private static final Color NEXT_ROW_TINT = new Color(0xE8, 0xF5, 0xE9);
    private static final Color STRIPE_ROW = new Color(0xF7, 0xF9, 0xFC);
    private static final Color SELECTED_ROW = new Color(0xD6, 0xE8, 0xFA);
    private static final Color HEADER_BACKGROUND = new Color(0xE3, 0xEE, 0xF9);
    private static final Color HEADER_TEXT = new Color(0x0D, 0x47, 0xA1);
    private static final Color GRID_LINE = new Color(0xE6, 0xEA, 0xEF);
    private static final Color TEXT = new Color(0x21, 0x21, 0x21);

    private PatientTables() {
    }

    @SuppressWarnings("serial")
    static JTable createTable(AbstractTableModel model, String placeholder) {
        return new JTable(model) {
            @Override
            public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
                Component cell = super.prepareRenderer(renderer, row, column);
                boolean next = model instanceof WaitingTableModel waiting
                        && waiting.isNextRow(convertRowIndexToModel(row));
                if (next) {
                    cell.setFont(cell.getFont().deriveFont(Font.BOLD));
                }
                if (isRowSelected(row)) {
                    cell.setBackground(SELECTED_ROW);
                    cell.setForeground(TEXT);
                } else if (next) {
                    cell.setBackground(NEXT_ROW_TINT);
                } else {
                    cell.setBackground(row % 2 == 0 ? Color.WHITE : STRIPE_ROW);
                }
                return cell;
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getRowCount() > 0) {
                    return;
                }
                Graphics2D g2 = (Graphics2D) g.create();
                try {
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                            RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setFont(getFont().deriveFont(Font.ITALIC, 14f));
                    g2.setColor(Color.GRAY);
                    int textWidth = g2.getFontMetrics().stringWidth(placeholder);
                    Rectangle visible = getVisibleRect();
                    g2.drawString(placeholder,
                            visible.x + (visible.width - textWidth) / 2,
                            visible.y + visible.height / 2);
                } finally {
                    g2.dispose();
                }
            }
        };
    }

    static void configureTable(JTable table, int avatarColumn) {
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setDefaultRenderer(new HeaderRenderer());
        table.setRowHeight(ROW_HEIGHT);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(GRID_LINE);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setForeground(TEXT);
        table.setSelectionBackground(SELECTED_ROW);
        table.setSelectionForeground(TEXT);

        TableColumnModel columns = table.getColumnModel();
        columns.getColumn(PRIORITY_COLUMN).setCellRenderer(new PriorityRenderer());
        columns.getColumn(PRIORITY_COLUMN).setMinWidth(PRIORITY_MIN_WIDTH);

        DefaultTableCellRenderer centered = new DefaultTableCellRenderer();
        centered.setHorizontalAlignment(JLabel.CENTER);
        columns.getColumn(0).setCellRenderer(centered);
        columns.getColumn(0).setMaxWidth(50);

        columns.getColumn(avatarColumn).setMinWidth(60);
        columns.getColumn(avatarColumn).setMaxWidth(60);
    }

    @SuppressWarnings("serial")
    private static final class HeaderRenderer extends DefaultTableCellRenderer {
        HeaderRenderer() {
            setOpaque(true);
            setBackground(HEADER_BACKGROUND);
            setForeground(HEADER_TEXT);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, GRID_LINE.darker()),
                    BorderFactory.createEmptyBorder(6, 6, 6, 6)));
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            setText(value == null ? "" : value.toString());
            setFont(table.getFont().deriveFont(Font.BOLD));
            setHorizontalAlignment(column == 0 ? JLabel.CENTER : JLabel.LEFT);
            return this;
        }
    }

    @SuppressWarnings("serial")
    private static final class PriorityRenderer extends DefaultTableCellRenderer {
        private static final int BADGE_HEIGHT = 20;
        private static final int BADGE_PADDING = 10;

        private Priority priority;

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, "", isSelected, hasFocus, row, column);
            priority = value instanceof Priority p ? p : null;
            setToolTipText(priority == null ? null : priority.getLabel() + " priority");
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (priority == null) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setFont(getFont().deriveFont(Font.BOLD, 11f));
                FontMetrics metrics = g2.getFontMetrics();
                String label = priority.getLabel();

                int width = metrics.stringWidth(label) + BADGE_PADDING * 2;
                int x = 6;
                int y = (getHeight() - BADGE_HEIGHT) / 2;
                g2.setColor(priority.getColor());
                g2.fill(new RoundRectangle2D.Double(x, y, width, BADGE_HEIGHT, BADGE_HEIGHT, BADGE_HEIGHT));

                g2.setColor(Color.WHITE);
                int textY = y + (BADGE_HEIGHT - metrics.getHeight()) / 2 + metrics.getAscent();
                g2.drawString(label, x + BADGE_PADDING, textY);
            } finally {
                g2.dispose();
            }
        }
    }
}
