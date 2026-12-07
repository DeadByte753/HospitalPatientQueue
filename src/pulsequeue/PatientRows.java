package pulsequeue;

/** A table model that can say which patient is on a given row. */
interface PatientRows {
    Patient patientAt(int modelRow);
}
