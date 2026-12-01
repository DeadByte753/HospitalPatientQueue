package pulsequeue;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.Component;
import java.awt.GridLayout;
import java.util.List;

final class RegisterPatientDialog {
    private RegisterPatientDialog() {
    }

    static void show(Component parent, PatientQueue queue, Runnable onRegistered) {
        JTextField idField = new JTextField(18);
        JTextField nameField = new JTextField(18);
        JComboBox<Priority> priorityBox = new JComboBox<>(Priority.values());
        priorityBox.setSelectedIndex(-1);

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.add(new JLabel("Patient ID:"));
        form.add(idField);
        form.add(new JLabel("Full name:"));
        form.add(nameField);
        form.add(new JLabel("Priority:"));
        form.add(priorityBox);

        while (true) {
            int result = JOptionPane.showConfirmDialog(parent, form, "Register Patient",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) {
                return;
            }

            String id = idField.getText().trim();
            String name = nameField.getText().trim();
            Priority priority = (Priority) priorityBox.getSelectedItem();

            List<String> errors = queue.validateRegistration(id, name, priority);
            if (!errors.isEmpty()) {
                JOptionPane.showMessageDialog(parent,
                        "Please fix the following:\n\n- " + String.join("\n- ", errors),
                        "Cannot register patient", JOptionPane.ERROR_MESSAGE);
                continue;
            }

            Patient patient = queue.admit(id, name, priority);
            onRegistered.run();
            JOptionPane.showMessageDialog(parent,
                    "Registered " + patient.getName() + " (" + patient.getId() + ")"
                            + "\nPriority: " + patient.getPriority()
                            + "\nPosition in queue: " + queue.positionOf(patient),
                    "Patient Registered", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
    }
}
