package assignment2.core;

/**
 * Micro-benchmarking utility that performs JVM warm-up to trigger JIT compilation,
 * stabilizes memory, and calculates averaged high-precision nanosecond timings.
 */
public final class BenchmarkRunner {

    private BenchmarkRunner() {
        // Utility class
    }

    /**
     * Executes a warm-up phase to ensure class loading and HotSpot JIT C1/C2 compilation.
     */
    public static void warmup(Runnable task, int warmupIterations) {
        for (int i = 0; i < warmupIterations; i++) {
            task.run();
        }
    }

    /**
     * Requests garbage collection and thread stabilization to produce reliable memory delta baselines.
     */
    public static void stabilizeMemory() {
        System.gc();
        try {
            Thread.sleep(30);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Measures total execution time and memory delta across repeated iterations.
     *
     * @param operationName Name of the operation being tested
     * @param category Benchmark category
     * @param workloadSize Elements/items processed per run
     * @param iterations Number of timed executions to average
     * @param task The executable lambda
     * @param estimatedObjects Estimated allocations per iteration
     * @param notes Additional contextual notes
     * @return Formatted BenchmarkResult
     */
    public static BenchmarkResult measure(String operationName,
                                          String category,
                                          long workloadSize,
                                          int iterations,
                                          Runnable task,
                                          long estimatedObjects,
                                          String notes) {
        int safeIterations = Math.max(1, iterations);

        // Pre-run warm-up if iterations > 1
        int warmupRounds = Math.min(5, Math.max(1, safeIterations / 2));
        for (int w = 0; w < warmupRounds; w++) {
            task.run();
        }

        stabilizeMemory();
        long memBefore = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();

        long startNanos = System.nanoTime();
        for (int i = 0; i < safeIterations; i++) {
            task.run();
        }
        long endNanos = System.nanoTime();

        long memAfter = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();
        long memDelta = Math.max(0, memAfter - memBefore);
        long totalNanos = endNanos - startNanos;

        return new BenchmarkResult(
                operationName,
                category,
                workloadSize,
                safeIterations,
                totalNanos,
                estimatedObjects * safeIterations,
                memDelta,
                notes
        );
    }
}
