package hospital;

import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumnModel;
import java.awt.Color;
import java.awt.Component;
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

    private PatientTables() {
    }

    @SuppressWarnings("serial")
    static JTable createTable(AbstractTableModel model, String placeholder) {
        return new JTable(model) {
            @Override
            public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
                Component cell = super.prepareRenderer(renderer, row, column);
                if (!(model instanceof WaitingTableModel waiting)) {
                    return cell;
                }
                boolean next = waiting.isNextRow(convertRowIndexToModel(row));
                if (next) {
                    cell.setFont(cell.getFont().deriveFont(Font.BOLD));
                }
                if (!isRowSelected(row)) {
                    cell.setBackground(next ? NEXT_ROW_TINT : getBackground());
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
        table.setRowHeight(ROW_HEIGHT);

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
