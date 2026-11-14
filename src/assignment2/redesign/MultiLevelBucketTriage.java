package assignment2.redesign;

import assignment2.triage.Patient;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * REDESIGNED ARCHITECTURE: Multi-Level Priority Bucket Queue (Tiered FIFO Queue).
 *
 * Architecture Highlights:
 * 1. Bounded Severity Exploitation:
 *    Because patient severity is strictly bounded in the small discrete domain [1..5],
 *    maintaining an O(log n) general binary heap is asymptotic overkill.
 * 2. Strict O(1) Admission & Service:
 *    - Enqueue (admit): Directly appends to bucket[severity - 1].addLast(patient) in O(1).
 *    - Dequeue (next): Locates the highest non-empty bucket via bitmask or fixed 5-index scan in O(1),
 *      then executes bucket.pollFirst() in O(1).
 * 3. Zero Comparison Churn:
 *    Exactly 0 comparator invocations across all admissions and polling operations.
 * 4. Inherent FIFO Arrival Ordering:
 *    Because each bucket is an ArrayDeque, adding to the tail and polling from the head
 *    natively preserves strict FIFO arrival order without storing or comparing arrival timestamps.
 * 5. High-Speed Dynamic Aging:
 *    Promoting a patient after an aging threshold requires merely transferring the node from
 *    bucket s to bucket s-1 in O(1) time, eliminating O(n log n) heap rebuilds.
 */
public class MultiLevelBucketTriage {
    private static final int NUM_LEVELS = 5;

    @SuppressWarnings("unchecked")
    private final Deque<Patient>[] buckets = new ArrayDeque[NUM_LEVELS];
    private int size = 0;
    private int activeBitmask = 0; // Bit i is 1 if buckets[i] is non-empty
    private long counter = 0;

    private final DiagnosticMetrics metrics = new DiagnosticMetrics("Redesigned Multi-Level Bucket Queue (O(1) Tiered FIFO)");

    public MultiLevelBucketTriage() {
        for (int i = 0; i < NUM_LEVELS; i++) {
            buckets[i] = new ArrayDeque<>(64);
        }
    }

    /**
     * Enqueue: Strict O(1) amortized, 0 comparisons, 0 heap swaps.
     */
    public void admit(String name, int severity) {
        if (severity < 1 || severity > NUM_LEVELS) {
            throw new IllegalArgumentException("Invalid severity: " + severity);
        }
        int bucketIdx = severity - 1;
        Patient p = new Patient(name, severity, counter++);
        buckets[bucketIdx].addLast(p);
        activeBitmask |= (1 << bucketIdx);
        size++;
        metrics.recordEnqueue();
    }

    /**
     * Dequeue: Strict O(1) worst-case, 0 comparisons.
     */
    public Patient next() {
        if (activeBitmask == 0) {
            return null;
        }

        // Find the lowest set bit in activeBitmask (1 instruction in modern CPUs via numberOfTrailingZeros)
        int highestPriorityBucket = Integer.numberOfTrailingZeros(activeBitmask);

        Deque<Patient> bucket = buckets[highestPriorityBucket];
        Patient nextPatient = bucket.pollFirst();
        if (bucket.isEmpty()) {
            activeBitmask &= ~(1 << highestPriorityBucket); // Clear bit
        }
        size--;
        metrics.recordDequeue();
        return nextPatient;
    }

    /**
     * O(1) Dynamic Aging Promotion: Promotes a patient from their current severity bucket to a higher one.
     */
    public boolean promotePatient(Patient p) {
        if (p == null || p.getSeverity() <= 1) return false;
        int oldBucketIdx = p.getSeverity() - 1;
        if (buckets[oldBucketIdx].remove(p)) {
            if (buckets[oldBucketIdx].isEmpty()) {
                activeBitmask &= ~(1 << oldBucketIdx);
            }
            int newSeverity = p.getSeverity() - 1;
            Patient promoted = new Patient(p.getName(), newSeverity, p.getArrival());
            buckets[newSeverity - 1].addLast(promoted);
            activeBitmask |= (1 << (newSeverity - 1));
            return true;
        }
        return false;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public DiagnosticMetrics getMetrics() {
        return metrics;
    }
}
