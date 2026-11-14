package assignment2.triage;

import java.util.Comparator;
import java.util.LinkedList;
import java.util.ListIterator;

/**
 * Alternative Concept: Sorted LinkedList Triage Queue.
 * - Admitting a patient: O(n) linear search to find insertion position.
 * - Serving the next patient: O(1) removal of head element.
 * - Space: Node overhead (24-32 bytes per patient).
 */
public class LinkedListTriage {
    private long counter = 0;
    private final LinkedList<Patient> list = new LinkedList<>();
    private final Comparator<Patient> order = Comparator
            .comparingInt(Patient::getSeverity)
            .thenComparingLong(Patient::getArrival);

    public void admit(String name, int severity) {
        Patient newPatient = new Patient(name, severity, counter++);
        // Linear scan to find correct sorted position: O(n)
        ListIterator<Patient> it = list.listIterator();
        while (it.hasNext()) {
            Patient current = it.next();
            if (order.compare(newPatient, current) < 0) {
                it.previous();
                it.add(newPatient);
                return;
            }
        }
        list.addLast(newPatient);
    }

    public Patient next() {
        return list.pollFirst(); // O(1) head unlink
    }

    public int size() {
        return list.size();
    }
}
