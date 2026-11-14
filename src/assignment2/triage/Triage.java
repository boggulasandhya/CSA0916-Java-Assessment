package assignment2.triage;

import java.util.Comparator;
import java.util.PriorityQueue;

/**
 * Exact implementation of the "Complete the Code" program from Page 14 of the assignment briefing.
 *
 * Expected Output:
 * Meena(S1) Kumar(S1) Lata(S2) Ravi(S3) John(S3) Asha(S5)
 */
public class Triage {
    private long counter = 0;

    // TODO 1: Create a PriorityQueue that serves the lowest severity number first and,
    // for equal severity, the earliest arrival first
    private final PriorityQueue<Patient> queue = new PriorityQueue<>(
            Comparator.comparingInt((Patient p) -> p.severity)
                      .thenComparingLong(p -> p.arrival)
    );

    public void admit(String name, int severity) {
        queue.add(new Patient(name, severity, counter++));
    }

    public Patient next() {
        return queue.poll();
    }

    public int size() {
        return queue.size();
    }

    public PriorityQueue<Patient> getRawQueue() {
        return queue;
    }

    public static void main(String[] args) {
        Triage er = new Triage();
        er.admit("Ravi", 3);
        er.admit("Meena", 1);
        er.admit("John", 3);
        er.admit("Asha", 5);
        er.admit("Kumar", 1);
        er.admit("Lata", 2);

        StringBuilder order = new StringBuilder();
        Patient p;
        while ((p = er.next()) != null) {
            order.append(p).append(' ');
        }
        System.out.println(order.toString().trim());
    }
}
