package assignment2.triage;

import java.util.Objects;

/**
 * Domain entity representing an Emergency Department patient.
 */
public class Patient {
    final String name;
    final int severity;
    final long arrival;
    final long arrivalTimestampMs;

    public Patient(String name, int severity, long arrival) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Patient name cannot be null or blank");
        }
        if (severity < 1 || severity > 5) {
            throw new IllegalArgumentException("Severity must be between 1 (critical) and 5 (minor), received: " + severity);
        }
        this.name = name.trim();
        this.severity = severity;
        this.arrival = arrival;
        this.arrivalTimestampMs = System.currentTimeMillis();
    }

    public String getName() {
        return name;
    }

    public int getSeverity() {
        return severity;
    }

    public long getArrival() {
        return arrival;
    }

    public long getArrivalTimestampMs() {
        return arrivalTimestampMs;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Patient)) return false;
        Patient patient = (Patient) o;
        return severity == patient.severity && arrival == patient.arrival && name.equals(patient.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, severity, arrival);
    }

    @Override
    public String toString() {
        return name + "(S" + severity + ")";
    }
}
