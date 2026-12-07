package pulsequeue;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.List;

/** The list of matches shown after Search Patient: one small card per patient found. */
@SuppressWarnings("serial")
final class SearchResultsPanel extends JPanel {
    private static final int WIDTH = 440;
    private static final int MAX_VISIBLE_ROWS = 5;

    SearchResultsPanel(PatientQueue queue, String text,
                       List<Patient> waiting, List<PatientQueue.ServedPatient> served) {
        super(new BorderLayout(0, 12));
        setOpaque(false);

        int count = waiting.size() + served.size();
        JLabel heading = new JLabel(count + (count == 1 ? " match" : " matches") + " for \"" + text.trim() + "\"");
        heading.setFont(Theme.font(Font.BOLD, 14f));
        heading.setForeground(Theme.TEXT);

        JPanel list = new JPanel();
        list.setOpaque(false);
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        for (Patient p : waiting) {
            addRow(list, createRow(p, p.getId() + "  ·  Waiting, rank " + queue.positionOf(p), false));
        }
        for (PatientQueue.ServedPatient s : served) {
            addRow(list, createRow(s.patient(),
                    s.patient().getId() + "  ·  Served at " + PatientQueue.TIME_FORMAT.format(s.servedAt()), true));
        }

        JComponent body = list;
        if (count > MAX_VISIBLE_ROWS) {
            JScrollPane scroll = new JScrollPane(list,
                    ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS, ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
            scroll.setBorder(null);
            scroll.setOpaque(false);
            scroll.getViewport().setOpaque(false);
            scroll.setVerticalScrollBar(PatientTables.thinScrollBar(JScrollBar.VERTICAL));
            scroll.getVerticalScrollBar().setOpaque(false);
            int rowHeight = list.getComponent(0).getPreferredSize().height + 8;
            scroll.setPreferredSize(new Dimension(WIDTH + 14, rowHeight * MAX_VISIBLE_ROWS));
            body = scroll;
        }

        add(heading, BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);
    }

    private static void addRow(JPanel list, JComponent row) {
        if (list.getComponentCount() > 0) {
            list.add(Box.createVerticalStrut(8));
        }
        list.add(row);
    }

    private static JComponent createRow(Patient patient, String detail, boolean served) {
        Surface row = new Surface(new BorderLayout(12, 0));
        row.setBorder(BorderFactory.createEmptyBorder(10, 12, 10 + Surface.SHADOW, 12));

        JLabel avatar = new JLabel(new PatientAvatar(patient, 36));

        JLabel name = new JLabel(patient.getName());
        name.setFont(Theme.font(Font.BOLD, 13.5f));
        name.setForeground(Theme.TEXT);
        JLabel info = new JLabel(detail);
        info.setFont(Theme.font(Font.PLAIN, 12f));
        info.setForeground(served ? Theme.deep(Priority.LOW.getColor()) : Theme.TEXT_MUTED);

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(name);
        text.add(Box.createVerticalStrut(2));
        text.add(info);

        row.add(avatar, BorderLayout.WEST);
        row.add(text, BorderLayout.CENTER);
        row.add(new PriorityChip(patient.getPriority()), BorderLayout.EAST);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        Dimension size = new Dimension(WIDTH, row.getPreferredSize().height);
        row.setPreferredSize(size);
        row.setMaximumSize(size);
        return row;
    }

    /** The same tinted priority chip used in the tables. */
    private static final class PriorityChip extends JComponent {
        private final Priority priority;

        PriorityChip(Priority priority) {
            this.priority = priority;
            setPreferredSize(new Dimension(100, 36));
        }

        @Override
        protected void paintComponent(Graphics g) {
            PatientTables.paintChip((Graphics2D) g, this, priority.getLabel(), priority.getColor(), 4, 24);
        }
    }
}
