package assignment2.core;

/**
 * Encapsulates the results of a benchmark execution, capturing time,
 * memory, operation counts, and estimated object allocations.
 */
public class BenchmarkResult {
    private final String operationName;
    private final String category;
    private final long workloadSize;
    private final int iterations;
    private final long totalNanos;
    private final double avgNanos;
    private final double avgMillis;
    private final double opsPerSecond;
    private final long estimatedIntermediateObjects;
    private final long memoryUsedBytes;
    private final String notes;

    public BenchmarkResult(String operationName,
                           String category,
                           long workloadSize,
                           int iterations,
                           long totalNanos,
                           long estimatedIntermediateObjects,
                           long memoryUsedBytes,
                           String notes) {
        this.operationName = operationName;
        this.category = category;
        this.workloadSize = workloadSize;
        this.iterations = Math.max(1, iterations);
        this.totalNanos = totalNanos;
        this.avgNanos = (double) totalNanos / this.iterations;
        this.avgMillis = this.avgNanos / 1_000_000.0;
        this.opsPerSecond = this.avgNanos > 0 ? (1_000_000_000.0 / this.avgNanos) * workloadSize : 0.0;
        this.estimatedIntermediateObjects = estimatedIntermediateObjects;
        this.memoryUsedBytes = memoryUsedBytes;
        this.notes = notes != null ? notes : "";
    }

    public String getOperationName() {
        return operationName;
    }

    public String getCategory() {
        return category;
    }

    public long getWorkloadSize() {
        return workloadSize;
    }

    public int getIterations() {
        return iterations;
    }

    public long getTotalNanos() {
        return totalNanos;
    }

    public double getAvgNanos() {
        return avgNanos;
    }

    public double getAvgMillis() {
        return avgMillis;
    }

    public double getOpsPerSecond() {
        return opsPerSecond;
    }

    public long getEstimatedIntermediateObjects() {
        return estimatedIntermediateObjects;
    }

    public long getMemoryUsedBytes() {
        return memoryUsedBytes;
    }

    public String getNotes() {
        return notes;
    }

    public String getFormattedMemory() {
        if (memoryUsedBytes < 1024) {
            return memoryUsedBytes + " B";
        } else if (memoryUsedBytes < 1024 * 1024) {
            return String.format("%.2f KB", memoryUsedBytes / 1024.0);
        } else {
            return String.format("%.2f MB", memoryUsedBytes / (1024.0 * 1024.0));
        }
    }

    public String getFormattedTime() {
        if (avgNanos < 1_000) {
            return String.format("%.1f ns", avgNanos);
        } else if (avgNanos < 1_000_000) {
            return String.format("%.2f us", avgNanos / 1_000.0);
        } else if (avgNanos < 1_000_000_000) {
            return String.format("%.2f ms", avgMillis);
        } else {
            return String.format("%.2f s", avgMillis / 1000.0);
        }
    }
}
