package pulsequeue;

import javax.swing.Icon;
import javax.swing.table.AbstractTableModel;
import java.util.List;

@SuppressWarnings("serial")
final class ServedTableModel extends AbstractTableModel implements PatientRows {
    static final int AVATAR_COLUMN = 2;
    static final int STATUS_COLUMN = 5;
    static final int SERVED_AT_COLUMN = 6;
    private static final String[] COLUMNS = {"#", "ID", "Avatar", "Name", "Priority", "Status", "Served At"};
    private List<PatientQueue.ServedPatient> served = List.of();
    private List<Icon> avatars = List.of();

    void setServed(List<PatientQueue.ServedPatient> served) {
        this.served = served;
        this.avatars = served.stream().<Icon>map(s -> new PatientAvatar(s.patient())).toList();
        fireTableDataChanged();
    }

    @Override
    public Patient patientAt(int modelRow) {
        return served.get(modelRow).patient();
    }

    @Override
    public Class<?> getColumnClass(int column) {
        return column == AVATAR_COLUMN ? Icon.class : Object.class;
    }

    @Override
    public int getRowCount() {
        return served.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMNS.length;
    }

    @Override
    public String getColumnName(int column) {
        return COLUMNS[column];
    }

    @Override
    public Object getValueAt(int row, int column) {
        PatientQueue.ServedPatient s = served.get(row);
        return switch (column) {
            case 0 -> row + 1;
            case 1 -> s.patient().getId();
            case AVATAR_COLUMN -> avatars.get(row);
            case 3 -> s.patient().getName();
            case 4 -> s.patient().getPriority();
            case STATUS_COLUMN -> s.patient().getStatus();
            case SERVED_AT_COLUMN -> PatientQueue.TIME_FORMAT.format(s.servedAt());
            default -> "";
        };
    }
}
