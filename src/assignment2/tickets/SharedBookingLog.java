package assignment2.tickets;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Diagnostic concurrency test verifying the safety of StringBuilder vs StringBuffer
 * in a multithreaded booking server environment.
 */
public class SharedBookingLog {

    public static class ConcurrencyResult {
        public final String className;
        public final int expectedEntries;
        public final int actualLength;
        public final boolean threadSafe;
        public final String exceptionMessage;

        public ConcurrencyResult(String className, int expectedEntries, int actualLength, boolean threadSafe, String exceptionMessage) {
            this.className = className;
            this.expectedEntries = expectedEntries;
            this.actualLength = actualLength;
            this.threadSafe = threadSafe;
            this.exceptionMessage = exceptionMessage;
        }
    }

    /**
     * Demonstrates concurrency hazards on StringBuilder when multiple threads append concurrently.
     */
    public static ConcurrencyResult testUnsynchronizedStringBuilder(int threadCount, int appendsPerThread) {
        StringBuilder sharedSb = new StringBuilder();
        ExecutorService pool = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);
        String[] errHolder = new String[1];

        String token = "X";
        for (int t = 0; t < threadCount; t++) {
            pool.submit(() -> {
                try {
                    for (int i = 0; i < appendsPerThread; i++) {
                        sharedSb.append(token);
                    }
                } catch (Exception e) {
                    errHolder[0] = e.getClass().getSimpleName() + ": " + e.getMessage();
                } finally {
                    latch.countDown();
                }
            });
        }

        try {
            latch.await();
        } catch (InterruptedException ignored) {}
        pool.shutdown();

        int expected = threadCount * appendsPerThread;
        int actual = sharedSb.length();
        boolean safe = (actual == expected) && (errHolder[0] == null);
        return new ConcurrencyResult("StringBuilder", expected, actual, safe, errHolder[0]);
    }

    /**
     * Demonstrates thread safety on StringBuffer under identical concurrent load.
     */
    public static ConcurrencyResult testSynchronizedStringBuffer(int threadCount, int appendsPerThread) {
        StringBuffer sharedSb = new StringBuffer();
        ExecutorService pool = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);
        String[] errHolder = new String[1];

        String token = "X";
        for (int t = 0; t < threadCount; t++) {
            pool.submit(() -> {
                try {
                    for (int i = 0; i < appendsPerThread; i++) {
                        sharedSb.append(token);
                    }
                } catch (Exception e) {
                    errHolder[0] = e.getClass().getSimpleName() + ": " + e.getMessage();
                } finally {
                    latch.countDown();
                }
            });
        }

        try {
            latch.await();
        } catch (InterruptedException ignored) {}
        pool.shutdown();

        int expected = threadCount * appendsPerThread;
        int actual = sharedSb.length();
        boolean safe = (actual == expected) && (errHolder[0] == null);
        return new ConcurrencyResult("StringBuffer", expected, actual, safe, errHolder[0]);
    }
}
