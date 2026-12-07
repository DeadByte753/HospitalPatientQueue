package pulsequeue;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.plaf.basic.BasicSplitPaneUI;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/** The main dashboard window: sidebar, next-patient card, statistics and the two tables. */
@SuppressWarnings("serial")
public final class QueueFrame extends JFrame {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter CLOCK_FORMAT = DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH);
    private static final int ACTIVITY_MS = 6000;

    private final PatientQueue queue;

    private final WaitingTableModel waitingModel = new WaitingTableModel();
    private final ServedTableModel servedModel = new ServedTableModel();
    private final JTable waitingTable = PatientTables.createTable(waitingModel, "No waiting patients",
            "Registered patients appear here in treatment order.", NavIcon.Glyph.WAITING);
    private final JTable servedTable = PatientTables.createTable(servedModel, "No patients served yet",
            "Served patients are listed here with the time.", NavIcon.Glyph.SERVED);

    private final NextPatientCard nextCard = new NextPatientCard();
    private final StatisticsPanel statisticsPanel = new StatisticsPanel();
    private final Pill activity = new Pill(Theme.ACCENT_SOFT, Theme.ACCENT_DARK);
    private final Pill clock = new Pill(Color.WHITE, Theme.TEXT, Theme.BORDER);
    private final JLabel dateLabel = new JLabel();
    private final Timer activityTimer = new Timer(ACTIVITY_MS, e -> activity.setVisible(false));

    private JSplitPane splitPane;
    private CardPanel waitingCard;
    private CardPanel servedCard;
    private SidebarButton serveNavButton;

    private boolean serving;

    public QueueFrame(PatientQueue queue) {
        super("PulseQueue");
        this.queue = queue;
        setIconImages(PulseLogo.windowIcons());

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                exitApplication();
            }

            @Override
            public void windowOpened(WindowEvent e) {
                splitPane.setDividerLocation(0.56);
            }
        });

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.PAGE);
        root.add(buildSidebar(), BorderLayout.WEST);
        root.add(buildMain(), BorderLayout.CENTER);
        setContentPane(root);

        activityTimer.setRepeats(false);
        nextCard.onServe(this::serveNextPatient);
        refresh();
        startClock();

        setSize(1280, 800);
        setMinimumSize(new Dimension(1120, 760));
        setLocationRelativeTo(null);
    }

    private JComponent buildSidebar() {
        Sidebar sidebar = new Sidebar(new StaffPanel(StaffPanel.GROUP_MEMBERS), this::exitApplication);
        sidebar.addPrimary("Register Patient", NavIcon.Glyph.PLUS, this::registerPatient);
        sidebar.addSection("QUEUE");
        serveNavButton = sidebar.addItem("Serve Next Patient", NavIcon.Glyph.SERVE, this::serveNextPatient);
        sidebar.addItem("Search Patient", NavIcon.Glyph.SEARCH, this::searchPatient);
        sidebar.addItem("Undo Registration", NavIcon.Glyph.UNDO, this::undoRegistration);
        sidebar.addSection("VIEW");
        sidebar.addItem("Display Waiting Patients", NavIcon.Glyph.WAITING, this::displayWaitingPatients);
        sidebar.addItem("Display Served Patients", NavIcon.Glyph.SERVED, this::displayServedPatients);
        return sidebar;
    }

    private JComponent buildMain() {
        JPanel main = new JPanel(new BorderLayout(0, 18));
        main.setOpaque(false);
        main.setBorder(BorderFactory.createEmptyBorder(22, 26, 20, 26));
        main.add(buildTopBar(), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 18));
        body.setOpaque(false);
        body.add(buildOverview(), BorderLayout.NORTH);
        body.add(buildTables(), BorderLayout.CENTER);
        main.add(body, BorderLayout.CENTER);
        return main;
    }

    private JComponent buildTopBar() {
        JLabel title = Theme.roomy(new JLabel("Patient Queue"));
        title.setFont(Theme.font(Font.BOLD, 24f));
        title.setForeground(Theme.TEXT);

        dateLabel.setFont(Theme.font(Font.PLAIN, 13f));
        dateLabel.setForeground(Theme.TEXT_MUTED);

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.add(title);
        heading.add(Box.createVerticalStrut(2));
        heading.add(dateLabel);

        activity.setFont(Theme.font(Font.BOLD, 12.5f));
        activity.setBorder(BorderFactory.createEmptyBorder(7, 14, 7, 14));
        activity.setVisible(false);

        clock.setIcon(new NavIcon(NavIcon.Glyph.CLOCK, Theme.TEXT_MUTED, 15));
        clock.setFont(Theme.font(Font.BOLD, 12.5f));
        clock.setBorder(BorderFactory.createEmptyBorder(7, 12, 7, 14));

        JPanel right = new JPanel(new GridBagLayout());
        right.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(0, 10, 0, 0);
        right.add(activity, c);
        right.add(clock, c);

        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        bar.add(heading, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private JComponent buildOverview() {
        JPanel overview = new JPanel(new GridBagLayout());
        overview.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.weighty = 1;
        c.gridx = 0;
        c.weightx = 0.56;
        nextCard.setPreferredSize(new Dimension(540, 156));
        overview.add(nextCard, c);
        c.gridx = 1;
        c.weightx = 0.44;
        c.insets = new Insets(0, 16, 0, 0);
        statisticsPanel.setPreferredSize(new Dimension(420, 156));
        overview.add(statisticsPanel, c);
        return overview;
    }

    private JComponent buildTables() {
        servedTable.getColumnModel().getColumn(ServedTableModel.SERVED_AT_COLUMN).setMinWidth(88);
        servedTable.getColumnModel().getColumn(ServedTableModel.SERVED_AT_COLUMN).setPreferredWidth(96);
        PatientTables.configureTable(waitingTable, WaitingTableModel.AVATAR_COLUMN,
                WaitingTableModel.STATUS_COLUMN, true);
        PatientTables.configureTable(servedTable, ServedTableModel.AVATAR_COLUMN,
                ServedTableModel.STATUS_COLUMN, false);

        JLabel tieBreakNote = new JLabel("Equal priorities are served in arrival order (first come, first served).");
        tieBreakNote.setFont(Theme.font(Font.ITALIC, 12f));
        tieBreakNote.setForeground(Theme.TEXT_MUTED);

        StyledButton removeButton = StyledButton.outlined("Remove Selected", Theme.DANGER);
        removeButton.setFont(Theme.font(Font.BOLD, 12f));
        removeButton.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        removeButton.addActionListener(e -> removeSelected());

        JPanel waitingFooter = new JPanel(new BorderLayout(8, 0));
        waitingFooter.add(tieBreakNote, BorderLayout.CENTER);
        waitingFooter.add(removeButton, BorderLayout.EAST);

        waitingCard = new CardPanel("Waiting", "In order of treatment: highest priority first",
                PatientTables.wrap(waitingTable), waitingFooter);
        waitingCard.setMinimumSize(new Dimension(420, 200));

        servedCard = new CardPanel("Served", "In the order patients were called",
                PatientTables.wrap(servedTable), null);
        servedCard.setMinimumSize(new Dimension(360, 200));

        splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, waitingCard, servedCard);
        splitPane.setResizeWeight(0.56);
        splitPane.setContinuousLayout(true);
        splitPane.setDividerSize(16);
        splitPane.setOpaque(false);
        splitPane.setBackground(Theme.PAGE);
        splitPane.setBorder(null);
        if (splitPane.getUI() instanceof BasicSplitPaneUI ui) {
            ui.getDivider().setBorder(null);
            ui.getDivider().setBackground(Theme.PAGE);
        }
        return splitPane;
    }

    private void startClock() {
        Runnable tick = () -> {
            LocalDateTime now = LocalDateTime.now();
            clock.setText(CLOCK_FORMAT.format(now));
            dateLabel.setText(DATE_FORMAT.format(now));
        };
        tick.run();
        Timer timer = new Timer(1000, e -> tick.run());
        timer.start();
    }

    private void showActivity(String message, Color tone) {
        activity.setText(message);
        activity.setColors(Theme.tint(tone), Theme.deep(tone));
        activity.setVisible(true);
        activityTimer.restart();
    }

    private void registerPatient() {
        RegisterPatientDialog.show(this, queue, patient -> {
            refresh();
            showActivity("Registered " + patient.getName() + "  ·  #" + queue.positionOf(patient) + " in line",
                    Theme.ACCENT);
        });
    }

    private void displayWaitingPatients() {
        splitPane.setDividerLocation(0.7);
        waitingTable.scrollRectToVisible(waitingTable.getCellRect(0, 0, true));
    }

    private void serveNextPatient() {
        if (serving) {
            return;
        }

        Patient served = queue.serveNext();
        if (served == null) {
            JOptionPane.showMessageDialog(this, "No patients are waiting.",
                    "Queue empty", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        Point from = rowLocationInLayer(waitingTable, waitingModel.rowOf(served));

        waitingModel.setPatients(queue.inOrder());
        updateStatistics();

        Point to = rowLocationInLayer(servedTable, queue.getServed().size() - 1);

        setServing(true);
        ServeAnimation.play(getLayeredPane(), served, from, to, () -> {
            setServing(false);
            finishServing(served);
        });
    }

    private void setServing(boolean value) {
        serving = value;
        serveNavButton.setEnabled(!value);
        nextCard.setServeEnabled(!value && queue.peek() != null);
    }

    private void finishServing(Patient patient) {
        refresh();
        int lastRow = servedModel.getRowCount() - 1;
        if (lastRow >= 0) {
            servedTable.setRowSelectionInterval(lastRow, lastRow);
            servedTable.scrollRectToVisible(servedTable.getCellRect(lastRow, 0, true));
        }
        showActivity("Served " + patient.getName(), Priority.LOW.getColor());
    }

    private Point rowLocationInLayer(JTable table, int row) {
        Rectangle visible = table.getVisibleRect();
        int y = Math.max(row, 0) * table.getRowHeight();
        y = Math.max(visible.y, Math.min(y, visible.y + visible.height - table.getRowHeight()));
        return SwingUtilities.convertPoint(table, visible.x + 6, y, getLayeredPane());
    }

    private void searchPatient() {
        String text = JOptionPane.showInputDialog(this, "Enter a patient ID or name:",
                "Search Patient", JOptionPane.QUESTION_MESSAGE);
        if (text == null || text.isBlank()) {
            return;
        }

        List<Patient> waitingMatches = queue.searchWaiting(text);
        List<PatientQueue.ServedPatient> servedMatches = queue.searchServed(text);
        if (!waitingMatches.isEmpty()) {
            int row = queue.positionOf(waitingMatches.get(0)) - 1;
            waitingTable.setRowSelectionInterval(row, row);
            waitingTable.scrollRectToVisible(waitingTable.getCellRect(row, 0, true));
        }

        if (waitingMatches.isEmpty() && servedMatches.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Not found: no patient matches \"" + text.trim() + "\".",
                    "Search Results", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        JOptionPane.showMessageDialog(this,
                new SearchResultsPanel(queue, text, waitingMatches, servedMatches),
                "Search Results", JOptionPane.PLAIN_MESSAGE);
    }

    private void displayServedPatients() {
        splitPane.setDividerLocation(0.35);
        int lastRow = servedModel.getRowCount() - 1;
        if (lastRow >= 0) {
            servedTable.scrollRectToVisible(servedTable.getCellRect(lastRow, 0, true));
        }
    }

    private void undoRegistration() {
        if (serving) {
            return; // an animation is running, so wait until it finishes
        }
        Patient last = queue.peekLastRegistration();
        if (last == null) {
            JOptionPane.showMessageDialog(this, "There is no registration to undo.",
                    "Nothing to undo", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                "Undo the last registration: " + last.getName() + " (" + last.getId() + ")?",
                "Confirm undo", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            queue.undoLastRegistration();
            refresh();
            showActivity("Undid registration of " + last.getName(), Priority.MEDIUM.getColor());
        }
    }

    private void exitApplication() {
        int choice = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to exit?", "Exit",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            savePatients();
            dispose();
            System.exit(0);
        }
    }

    private void savePatients() {
        try {
            PatientStore.save(PatientStore.DEFAULT_FILE, queue);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Patients could not be saved: " + e.getMessage(),
                    "Save failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void removeSelected() {
        int row = waitingTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a patient in the waiting table first.",
                    "Nothing selected", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Patient patient = waitingModel.getPatientAt(waitingTable.convertRowIndexToModel(row));
        int choice = JOptionPane.showConfirmDialog(this,
                "Remove " + patient.getName() + " from the queue?",
                "Confirm removal", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            queue.remove(patient);
            refresh();
            showActivity("Removed " + patient.getName(), Theme.DANGER);
        }
    }

    private void refresh() {
        waitingModel.setPatients(queue.inOrder());
        servedModel.setServed(queue.getServed());
        updateStatistics();
    }

    private void updateStatistics() {
        int highWaiting = (int) queue.inOrder().stream()
                .filter(p -> p.getPriority() == Priority.HIGH)
                .count();
        statisticsPanel.update(queue.size(), queue.getServed().size(), highWaiting);
        waitingCard.setCount(waitingModel.getRowCount());
        servedCard.setCount(servedModel.getRowCount());
        nextCard.update(queue.peek(), queue.size());
        nextCard.setServeEnabled(!serving && queue.peek() != null);
    }
}
