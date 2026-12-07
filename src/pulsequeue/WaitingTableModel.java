package pulsequeue;

import javax.swing.Icon;
import javax.swing.table.AbstractTableModel;
import java.util.List;

@SuppressWarnings("serial")
final class WaitingTableModel extends AbstractTableModel implements PatientRows {
    static final int AVATAR_COLUMN = 2;
    static final int STATUS_COLUMN = 5;
    private static final String[] COLUMNS = {"Rank", "Patient ID", "Avatar", "Name", "Priority", "Status"};
    private List<Patient> patients = List.of();
    private List<Icon> avatars = List.of();

    void setPatients(List<Patient> patients) {
        this.patients = patients;
        this.avatars = patients.stream().<Icon>map(PatientAvatar::new).toList();
        fireTableDataChanged();
    }

    Patient getPatientAt(int row) {
        return patients.get(row);
    }

    @Override
    public Patient patientAt(int modelRow) {
        return patients.get(modelRow);
    }

    boolean isNextRow(int row) {
        return row == 0 && !patients.isEmpty();
    }

    int rowOf(Patient patient) {
        for (int i = 0; i < patients.size(); i++) {
            if (patients.get(i) == patient) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public Class<?> getColumnClass(int column) {
        return column == AVATAR_COLUMN ? Icon.class : Object.class;
    }

    @Override
    public int getRowCount() {
        return patients.size();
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
        Patient p = patients.get(row);
        return switch (column) {
            case 0 -> row + 1;
            case 1 -> p.getId();
            case AVATAR_COLUMN -> avatars.get(row);
            case 3 -> p.getName();
            case 4 -> p.getPriority();
            case STATUS_COLUMN -> isNextRow(row) ? "Next" : p.getStatus().toString();
            default -> "";
        };
    }
}
