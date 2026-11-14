package assignment2.redesign;

import assignment2.triage.Patient;

import java.util.Comparator;
import java.util.PriorityQueue;

/**
 * Diagnostic instrumented wrapper around the Original Q6 PriorityQueue Triage.
 * Tracks every comparison operation performed by the min-heap comparator.
 */
public class OriginalTriageAdapter {
    private long counter = 0;
    private final DiagnosticMetrics metrics = new DiagnosticMetrics("Original PriorityQueue (Binary Min-Heap)");

    private final PriorityQueue<Patient> heap;

    public OriginalTriageAdapter(int initialCapacity) {
        Comparator<Patient> instrumentedComparator = (p1, p2) -> {
            metrics.recordComparison();
            int cmp = Integer.compare(p1.getSeverity(), p2.getSeverity());
            if (cmp != 0) return cmp;
            return Long.compare(p1.getArrival(), p2.getArrival());
        };
        this.heap = new PriorityQueue<>(Math.max(16, initialCapacity), instrumentedComparator);
    }

    public OriginalTriageAdapter() {
        this(16);
    }

    public void admit(String name, int severity) {
        heap.add(new Patient(name, severity, counter++));
        metrics.recordEnqueue();
    }

    public Patient next() {
        Patient p = heap.poll();
        if (p != null) {
            metrics.recordDequeue();
        }
        return p;
    }

    public int size() {
        return heap.size();
    }

    public DiagnosticMetrics getMetrics() {
        return metrics;
    }
}
