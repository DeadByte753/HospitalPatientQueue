package pulsequeue;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.plaf.basic.BasicSplitPaneUI;
import java.io.IOException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;

@SuppressWarnings("serial")
public final class QueueFrame extends JFrame {
    private final PatientQueue queue;

    private final WaitingTableModel waitingModel = new WaitingTableModel();
    private final ServedTableModel servedModel = new ServedTableModel();
    private final JTable waitingTable = PatientTables.createTable(waitingModel, "No waiting patients");
    private final JTable servedTable = PatientTables.createTable(servedModel, "No patients served yet");

    private JSplitPane splitPane;
    private CardPanel waitingCard;
    private CardPanel servedCard;
    private JButton serveButton;
    private final JLabel statusLabel = new JLabel();
    private final StatisticsPanel statisticsPanel = new StatisticsPanel();

    private boolean serving;

    public QueueFrame(PatientQueue queue) {
        super("PulseQueue");
        this.queue = queue;

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                exitApplication();
            }

            @Override
            public void windowOpened(WindowEvent e) {
                splitPane.setDividerLocation(0.58);
            }
        });

        setLayout(new BorderLayout(8, 8));
        getContentPane().setBackground(CardPanel.PAGE_BACKGROUND);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(new StaffPanel(StaffPanel.GROUP_MEMBERS), BorderLayout.NORTH);
        top.add(buildButtonBar(), BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        add(buildCenterPanel(), BorderLayout.CENTER);

        statusLabel.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        statisticsPanel.setOpaque(false);
        bottom.setBorder(BorderFactory.createEmptyBorder(0, 8, 6, 8));
        bottom.add(statisticsPanel, BorderLayout.WEST);
        bottom.add(statusLabel, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        refresh();

        setSize(1150, 660);
        setLocationRelativeTo(null);
    }

    private JPanel buildButtonBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        bar.setOpaque(false);
        bar.add(withAction(StyledButton.filled("Register Patient", StyledButton.BLUE), this::registerPatient));
        bar.add(withAction(StyledButton.outlined("Display Waiting Patients", StyledButton.BLUE),
                this::displayWaitingPatients));
        serveButton = withAction(StyledButton.filled("Serve Next Patient", StyledButton.GREEN), this::serveNextPatient);
        bar.add(serveButton);
        bar.add(withAction(StyledButton.outlined("Search Patient", StyledButton.BLUE), this::searchPatient));
        bar.add(withAction(StyledButton.outlined("Display Served Patients", StyledButton.BLUE),
                this::displayServedPatients));
        bar.add(withAction(StyledButton.outlined("Undo Registration", StyledButton.RED), this::undoRegistration));
        bar.add(withAction(StyledButton.filled("Exit", StyledButton.RED), this::exitApplication));
        return bar;
    }

    private static JButton withAction(JButton button, Runnable action) {
        button.addActionListener(e -> action.run());
        return button;
    }

    private JComponent buildCenterPanel() {
        PatientTables.configureTable(waitingTable, WaitingTableModel.AVATAR_COLUMN);
        PatientTables.configureTable(servedTable, ServedTableModel.AVATAR_COLUMN);
        waitingTable.getColumnModel().getColumn(WaitingTableModel.STATUS_COLUMN).setPreferredWidth(80);
        servedTable.getColumnModel().getColumn(ServedTableModel.SERVED_AT_COLUMN).setMinWidth(84);

        JButton removeButton = new JButton("Remove Selected");
        removeButton.addActionListener(e -> removeSelected());

        JLabel tieBreakNote = new JLabel(
                "Note: equal priorities are served in arrival order (first come, first served).");
        tieBreakNote.setFont(tieBreakNote.getFont().deriveFont(Font.ITALIC));
        tieBreakNote.setForeground(Color.DARK_GRAY);

        JPanel waitingFooter = new JPanel(new BorderLayout(8, 0));
        waitingFooter.add(tieBreakNote, BorderLayout.CENTER);
        waitingFooter.add(removeButton, BorderLayout.EAST);

        waitingCard = new CardPanel("in order of treatment", wrapTable(waitingTable), waitingFooter);
        waitingCard.setPreferredSize(new Dimension(680, 300));

        servedCard = new CardPanel("in order served", wrapTable(servedTable), null);
        servedCard.setPreferredSize(new Dimension(450, 300));

        splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, waitingCard, servedCard);
        splitPane.setResizeWeight(0.6);
        splitPane.setContinuousLayout(true);
        splitPane.setDividerSize(12);
        splitPane.setOpaque(false);
        splitPane.setBackground(CardPanel.PAGE_BACKGROUND);
        splitPane.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
        if (splitPane.getUI() instanceof BasicSplitPaneUI ui) {
            ui.getDivider().setBorder(null);
        }
        return splitPane;
    }

    private static JScrollPane wrapTable(JTable table) {
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(0xE6, 0xEA, 0xEF)));
        scroll.getViewport().setBackground(Color.WHITE);
        return scroll;
    }

    private void registerPatient() {
        RegisterPatientDialog.show(this, queue, this::refresh);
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

        serving = true;
        serveButton.setEnabled(false);
        ServeAnimation.play(getLayeredPane(), served, from, to, () -> {
            serving = false;
            finishServing(served);
        });
    }

    private void finishServing(Patient patient) {
        refresh();
        int lastRow = servedModel.getRowCount() - 1;
        if (lastRow >= 0) {
            servedTable.setRowSelectionInterval(lastRow, lastRow);
            servedTable.scrollRectToVisible(servedTable.getCellRect(lastRow, 0, true));
        }
        serveButton.setEnabled(true);
        statusLabel.setText(statusLabel.getText() + "   |   Just served: " + patient.getName());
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
        if (!waitingMatches.isEmpty()) {
            int row = queue.positionOf(waitingMatches.get(0)) - 1;
            waitingTable.setRowSelectionInterval(row, row);
            waitingTable.scrollRectToVisible(waitingTable.getCellRect(row, 0, true));
        }

        JOptionPane.showMessageDialog(this, queue.formatSearchResults(text),
                "Search Results", JOptionPane.INFORMATION_MESSAGE);
    }

    private void displayServedPatients() {
        splitPane.setDividerLocation(0.3);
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
            JOptionPane.showMessageDialog(this, "Select a patient in the queue first.",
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
        }
    }

    private void refresh() {
        waitingModel.setPatients(queue.inOrder());
        servedModel.setServed(queue.getServed());
        updateStatistics();
    }

    private void updateStatistics() {
        statisticsPanel.update(queue.size(), queue.getServed().size());
        waitingCard.setHeading("Waiting · " + waitingModel.getRowCount());
        servedCard.setHeading("Served · " + servedModel.getRowCount());
        Patient next = queue.peek();
        statusLabel.setText(next != null
                ? "Next: " + next.getName() + " (" + next.getPriority() + ")"
                : "No waiting patients");
    }
}
