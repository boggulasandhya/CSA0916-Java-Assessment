package assignment2.triage;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

/**
 * Starvation-free emergency triage queue incorporating dynamic priority aging.
 *
 * Fair Waiting Rule:
 * Patients who wait longer than a configurable threshold have their effective severity
 * upgraded by 1 tier (e.g. Severity 5 -> Severity 4) for every elapsed window,
 * capping at Severity 1 (critical). This mathematically guarantees that no patient starves.
 */
public class FairTriage {
    private long counter = 0;
    private final long agingIntervalMs;

    public static class AgedPatient extends Patient {
        private final long admittedAtMs;

        public AgedPatient(String name, int severity, long arrival, long admittedAtMs) {
            super(name, severity, arrival);
            this.admittedAtMs = admittedAtMs;
        }

        public int calculateEffectiveSeverity(long currentSimulatedTimeMs, long intervalMs) {
            long waitedMs = Math.max(0, currentSimulatedTimeMs - admittedAtMs);
            int promotions = (int) (waitedMs / intervalMs);
            return Math.max(1, getSeverity() - promotions);
        }
    }

    private final List<AgedPatient> waitingPool = new ArrayList<>();

    public FairTriage(long agingIntervalMs) {
        this.agingIntervalMs = Math.max(10, agingIntervalMs);
    }

    public void admit(String name, int severity, long admissionTimeMs) {
        waitingPool.add(new AgedPatient(name, severity, counter++, admissionTimeMs));
    }

    /**
     * Polls the next patient based on dynamic effective severity evaluated at currentSimulatedTimeMs.
     */
    public AgedPatient next(long currentSimulatedTimeMs) {
        if (waitingPool.isEmpty()) return null;

        // Comparator based on dynamic effective severity, breaking ties with arrival counter
        Comparator<AgedPatient> fairOrder = Comparator
                .comparingInt((AgedPatient p) -> p.calculateEffectiveSeverity(currentSimulatedTimeMs, agingIntervalMs))
                .thenComparingLong(Patient::getArrival);

        AgedPatient best = waitingPool.get(0);
        int bestIdx = 0;

        for (int i = 1; i < waitingPool.size(); i++) {
            AgedPatient candidate = waitingPool.get(i);
            if (fairOrder.compare(candidate, best) < 0) {
                best = candidate;
                bestIdx = i;
            }
        }
        return waitingPool.remove(bestIdx);
    }

    public int size() {
        return waitingPool.size();
    }
}
