package assignment2.tickets;

import assignment2.core.BenchmarkResult;
import assignment2.core.BenchmarkRunner;
import assignment2.core.OutputFormatter;

import java.util.ArrayList;
import java.util.List;

/**
 * Rigorous benchmark and verification suite for Q1: Railway e-Ticket Generation.
 */
public class TicketBenchmark {

    public static void runAll() {
        OutputFormatter.printBanner("Q1: RAILWAY E-TICKET GENERATION BENCHMARK",
                "Investigating String (+), StringBuilder, StringBuffer, and StringJoiner");

        printTheoreticalPredictions();

        List<BenchmarkResult> results = new ArrayList<>();

        // ----------------------------------------------------
        // Workload 1: Short ticket (10 tickets, 8 fields each)
        // ----------------------------------------------------
        OutputFormatter.printSection("Workload 1: Short Ticket (10 tickets x 8 fields)");
        List<Ticket> wl1Tickets = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            wl1Tickets.add(Ticket.generateSynthetic("PNR-W1-" + (1000 + i), 8));
        }

        TicketService sConcat = new StringConcatTicketService();
        TicketService sBuilder = new StringBuilderTicketService();
        TicketService sBuffer = new StringBufferTicketService();
        ModernStringTicketService sModern = new ModernStringTicketService();

        results.add(BenchmarkRunner.measure("String (+)", "Workload 1", 10, 50,
                () -> sConcat.buildBatch(wl1Tickets), 10 * 8, "Creates ~80 intermediate Strings"));
        results.add(BenchmarkRunner.measure("StringBuilder", "Workload 1", 10, 50,
                () -> sBuilder.buildBatch(wl1Tickets), 10, "Pre-sized buffer, zero inter-allocations"));
        results.add(BenchmarkRunner.measure("StringBuffer", "Workload 1", 10, 50,
                () -> sBuffer.buildBatch(wl1Tickets), 10, "Synchronized methods overhead"));
        results.add(BenchmarkRunner.measure("StringJoiner", "Workload 1", 10, 50,
                () -> sModern.buildBatch(wl1Tickets), 10, "Encapsulates StringBuilder internally"));

        // ----------------------------------------------------
        // Workload 2: Bulk Batch (1,000 tickets x 50 fields each)
        // Note: Scaled to 1,000 in interactive runs to allow String (+) to finish in reasonable time,
        // while clearly illustrating asymptotic differences.
        // ----------------------------------------------------
        OutputFormatter.printSection("Workload 2: Bulk Batch (1,000 tickets x 50 fields = 50,000 field operations)");
        List<Ticket> wl2Tickets = new ArrayList<>();
        for (int i = 0; i < 1000; i++) {
            wl2Tickets.add(Ticket.generateSynthetic("PNR-W2-" + (20000 + i), 50));
        }

        results.add(BenchmarkRunner.measure("String (+)", "Workload 2", 1000, 5,
                () -> sConcat.buildBatch(wl2Tickets), 1000L * 50, "Repeated copying across 50,000 fields"));
        results.add(BenchmarkRunner.measure("StringBuilder", "Workload 2", 1000, 5,
                () -> sBuilder.buildBatch(wl2Tickets), 1000, "Amortized O(n) array expansion"));
        results.add(BenchmarkRunner.measure("StringBuffer", "Workload 2", 1000, 5,
                () -> sBuffer.buildBatch(wl2Tickets), 1000, "Repeated monitor lock acquisition"));
        results.add(BenchmarkRunner.measure("StringJoiner", "Workload 2", 1000, 5,
                () -> sModern.buildBatch(wl2Tickets), 1000, "Clean declarative delimiter handling"));

        // ----------------------------------------------------
        // Workload 3: Deep Concatenation (1 Mega-Ticket with 3,000 fields)
        // Directly demonstrates the O(n^2) quadratic explosion of repeated (+)
        // ----------------------------------------------------
        OutputFormatter.printSection("Workload 3: Extreme Deep Single Ticket (1 ticket x 3,000 fields)");
        Ticket wl3Ticket = Ticket.generateSynthetic("PNR-MEGA-001", 3000);

        results.add(BenchmarkRunner.measure("String (+)", "Workload 3", 3000, 3,
                () -> sConcat.buildTicket(wl3Ticket), 3000, "O(n^2) char copies: ~4.5M chars copied!"));
        results.add(BenchmarkRunner.measure("StringBuilder", "Workload 3", 3000, 3,
                () -> sBuilder.buildTicket(wl3Ticket), 1, "O(n) char copies: exactly 1 buffer resized"));
        results.add(BenchmarkRunner.measure("StringBuffer", "Workload 3", 3000, 3,
                () -> sBuffer.buildTicket(wl3Ticket), 1, "O(n) char copies + synchronization"));
        results.add(BenchmarkRunner.measure("StringJoiner", "Workload 3", 3000, 3,
                () -> sModern.buildWithStringJoiner(wl3Ticket), 1, "O(n) char copies with delimiters"));

        // Display summary table
        OutputFormatter.printSection("Consolidated Performance Benchmark Table");
        OutputFormatter.printBenchmarkTable(results);

        // Visual comparison for Workload 3
        List<String> w3Labels = List.of("String (+)", "StringBuilder", "StringBuffer", "StringJoiner");
        List<Double> w3Times = List.of(
                results.get(8).getAvgMillis(),
                results.get(9).getAvgMillis(),
                results.get(10).getAvgMillis(),
                results.get(11).getAvgMillis()
        );
        OutputFormatter.printBarChart("Workload 3 Latency (Lower is Better)", w3Labels, w3Times, "ms");

        // Concurrency test for Multithreaded Booking Log
        runConcurrencyVerification();

        // Print final architectural design decision
        printDesignDecision();
    }

    private static void printTheoreticalPredictions() {
        System.out.println("PRE-IMPLEMENTATION PREDICTIONS (Based on String Immutability & Object Creation):");
        System.out.println("1. String (+): In Java, String is immutable. Each '+' in a loop compiles to a new");
        System.out.println("   StringBuilder allocation or string copy. Appending n fields of length m results in");
        System.out.println("   sum_{i=1}^n (i * m) = O(n^2 * m) characters copied, generating O(n) temporary objects.");
        System.out.println("   Prediction: Severe performance degradation as field count increases.");
        System.out.println("2. StringBuilder: Maintains a mutable char[]/byte[] buffer. Appending is amortized O(1),");
        System.out.println("   yielding total O(n) time and O(1) buffer reallocations.");
        System.out.println("   Prediction: Fastest single-threaded execution by orders of magnitude.");
        System.out.println("3. StringBuffer: Similar to StringBuilder but all append methods are synchronized.");
        System.out.println("   Prediction: Slightly slower than StringBuilder due to thread monitor acquire/release overhead.");
    }

    private static void runConcurrencyVerification() {
        OutputFormatter.printSection("Multithreaded Booking Log Concurrency Simulation");
        int threads = 10;
        int appendsPerThread = 2000;
        int expectedTotal = threads * appendsPerThread;

        System.out.println("Spawning " + threads + " concurrent worker threads, each writing "
                + appendsPerThread + " log entries (Total expected: " + expectedTotal + " entries)...");

        SharedBookingLog.ConcurrencyResult sbRes = SharedBookingLog.testUnsynchronizedStringBuilder(threads, appendsPerThread);
        System.out.printf("  [StringBuilder] Expected: %,d | Actual: %,d | Safe: %s | Error: %s%n",
                sbRes.expectedEntries, sbRes.actualLength, sbRes.threadSafe ? "YES" : "NO (CORRUPTED / LOST DATA)",
                sbRes.exceptionMessage != null ? sbRes.exceptionMessage : "None");

        SharedBookingLog.ConcurrencyResult sbufRes = SharedBookingLog.testSynchronizedStringBuffer(threads, appendsPerThread);
        System.out.printf("  [StringBuffer ] Expected: %,d | Actual: %,d | Safe: %s | Error: %s%n",
                sbufRes.expectedEntries, sbufRes.actualLength, sbufRes.threadSafe ? "YES (100% INTEGRITY)" : "NO",
                sbufRes.exceptionMessage != null ? sbufRes.exceptionMessage : "None");
    }

    private static void printDesignDecision() {
        OutputFormatter.printSection("Architectural Design Decision & Defense");
        System.out.println("RECOMMENDATION FOR MULTITHREADED BOOKING SYSTEM:");
        System.out.println("  1. Per-Ticket Text Generation: USE StringBuilder.");
        System.out.println("     Defense: Ticket generation is confined to the calling worker thread's stack frame.");
        System.out.println("     There is zero multi-thread sharing of the ticket buffer. Using StringBuffer or synchronization");
        System.out.println("     would needlessly incur locking overhead with zero concurrency benefit.");
        System.out.println("  2. Shared Booking Audit Log: USE StringBuffer or Concurrent Queue (e.g. BlockingQueue / Log4j).");
        System.out.println("     Defense: Multiple booking threads concurrently write to the shared destination.");
        System.out.println("     StringBuilder is inherently non-thread-safe: concurrent appends cause silent race conditions,");
        System.out.println("     overwritten characters, lost transactions, and intermittent ArrayIndexOutOfBoundsException.");
        System.out.println("     StringBuffer provides mutual exclusion via internal synchronization locks.");
    }

    public static void main(String[] args) {
        runAll();
    }
}
