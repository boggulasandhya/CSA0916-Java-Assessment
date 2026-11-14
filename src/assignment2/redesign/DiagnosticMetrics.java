package assignment2.redesign;

/**
 * Diagnostic metrics accumulator capturing precise execution telemetry:
 * time, operation counts, comparator comparisons, and memory delta.
 */
public class DiagnosticMetrics {
    private final String implementationName;
    private long enqueueCount;
    private long dequeueCount;
    private long comparisonCount;
    private long totalNanos;
    private long memoryUsedBytes;

    public DiagnosticMetrics(String implementationName) {
        this.implementationName = implementationName;
    }

    public void recordEnqueue() {
        enqueueCount++;
    }

    public void recordDequeue() {
        dequeueCount++;
    }

    public void recordComparison() {
        comparisonCount++;
    }

    public void setExecutionTime(long nanos) {
        this.totalNanos = nanos;
    }

    public void setMemoryUsed(long bytes) {
        this.memoryUsedBytes = bytes;
    }

    public String getImplementationName() {
        return implementationName;
    }

    public long getEnqueueCount() {
        return enqueueCount;
    }

    public long getDequeueCount() {
        return dequeueCount;
    }

    public long getComparisonCount() {
        return comparisonCount;
    }

    public long getTotalNanos() {
        return totalNanos;
    }

    public double getMillis() {
        return totalNanos / 1_000_000.0;
    }

    public long getMemoryUsedBytes() {
        return memoryUsedBytes;
    }

    public double getThroughputOpsPerSec() {
        long totalOps = enqueueCount + dequeueCount;
        if (totalNanos == 0) return 0.0;
        return ((double) totalOps / totalNanos) * 1_000_000_000.0;
    }
}
