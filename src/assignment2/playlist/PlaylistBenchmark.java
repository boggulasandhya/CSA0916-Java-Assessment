package assignment2.playlist;

import assignment2.core.BenchmarkResult;
import assignment2.core.BenchmarkRunner;
import assignment2.core.OutputFormatter;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;

/**
 * Rigorous benchmark comparing ArrayList vs LinkedList vs ArrayDeque for music playlists.
 */
public class PlaylistBenchmark {

    private static Song createSong(int id) {
        return new Song("S-" + id, "Track Title " + id, "Artist " + (id % 50), 180 + (id % 120));
    }

    public static void runAll() {
        OutputFormatter.printBanner("Q2: MUSIC PLAYLIST EDITOR BENCHMARK",
                "Comparative Analysis: ArrayList vs LinkedList vs ArrayDeque");

        printTheoreticalOverview();

        int[] sizes = { 1_000, 20_000, 100_000 };
        List<BenchmarkResult> results = new ArrayList<>();

        for (int size : sizes) {
            OutputFormatter.printSection("Playlist Size N = " + String.format("%,d", size));

            // Populate baseline lists
            List<Song> arrayList = new ArrayList<>(size);
            List<Song> linkedList = new LinkedList<>();
            for (int i = 0; i < size; i++) {
                Song s = createSong(i);
                arrayList.add(s);
                linkedList.add(s);
            }

            // 1. Add at end
            Song newSongEnd = createSong(999999);
            results.add(BenchmarkRunner.measure("ArrayList.add(end)", "Size " + size, 1, 100,
                    () -> arrayList.add(newSongEnd), 0, "Amortized O(1), contiguous buffer"));
            results.add(BenchmarkRunner.measure("LinkedList.add(end)", "Size " + size, 1, 100,
                    () -> linkedList.add(newSongEnd), 1, "O(1) pointer updates, allocates Node"));

            // 2. Random Access get(k)
            int midIndex = size / 2;
            results.add(BenchmarkRunner.measure("ArrayList.get(k)", "Size " + size, 1, 100,
                    () -> { Song s = arrayList.get(midIndex); }, 0, "Strict O(1) index calculation"));
            results.add(BenchmarkRunner.measure("LinkedList.get(k)", "Size " + size, 1, 50,
                    () -> { Song s = linkedList.get(midIndex); }, 0, "O(n) node traversal to middle"));

            // 3. Iteration
            results.add(BenchmarkRunner.measure("ArrayList.iterate", "Size " + size, size, 10,
                    () -> {
                        long totalDuration = 0;
                        for (Song s : arrayList) totalDuration += s.getDurationSeconds();
                    }, 0, "Contiguous cache locality (L1/L2 hits)"));
            results.add(BenchmarkRunner.measure("LinkedList.iterate", "Size " + size, size, 10,
                    () -> {
                        long totalDuration = 0;
                        for (Song s : linkedList) totalDuration += s.getDurationSeconds();
                    }, 0, "Pointer chasing cache misses"));

            // 4. Insert at Front (scaled operations to avoid long runtimes on Large N)
            int frontOps = size <= 20_000 ? 500 : 100;
            results.add(BenchmarkRunner.measure("ArrayList.add(0)", "Size " + size, frontOps, 5,
                    () -> {
                        for (int i = 0; i < frontOps; i++) arrayList.add(0, newSongEnd);
                    }, 0, "O(n) System.arraycopy memory shifts"));
            results.add(BenchmarkRunner.measure("LinkedList.add(0)", "Size " + size, frontOps, 5,
                    () -> {
                        for (int i = 0; i < frontOps; i++) linkedList.add(0, newSongEnd);
                    }, frontOps, "O(1) head pointer update"));

            // 5. Remove from Front
            results.add(BenchmarkRunner.measure("ArrayList.remove(0)", "Size " + size, frontOps, 5,
                    () -> {
                        for (int i = 0; i < frontOps; i++) arrayList.remove(0);
                    }, 0, "O(n) shifting left"));
            results.add(BenchmarkRunner.measure("LinkedList.remove(0)", "Size " + size, frontOps, 5,
                    () -> {
                        for (int i = 0; i < frontOps; i++) linkedList.remove(0);
                    }, 0, "O(1) head unlink"));

            // 6. Insert in Middle
            int midOps = size <= 20_000 ? 200 : 50;
            results.add(BenchmarkRunner.measure("ArrayList.add(mid)", "Size " + size, midOps, 5,
                    () -> {
                        for (int i = 0; i < midOps; i++) arrayList.add(arrayList.size() / 2, newSongEnd);
                    }, 0, "O(n/2) copy shifts"));
            results.add(BenchmarkRunner.measure("LinkedList.add(mid)", "Size " + size, midOps, 5,
                    () -> {
                        for (int i = 0; i < midOps; i++) linkedList.add(linkedList.size() / 2, newSongEnd);
                    }, midOps, "O(n/2) traversal + O(1) link"));
        }

        OutputFormatter.printSection("Consolidated Benchmark Metrics Table");
        OutputFormatter.printBenchmarkTable(results);

        // ----------------------------------------------------
        // Up Next Queue Evaluation (Changed Condition)
        // ----------------------------------------------------
        runUpNextQueueEvaluation();

        // Complexity Table & Engineering Boundary
        printComplexityAnalysis();
    }

    private static void runUpNextQueueEvaluation() {
        OutputFormatter.printSection("Changed Condition: 'Up Next' Queue (Double-Ended Operations)");
        int opsCount = 50_000;
        System.out.printf("Simulating %,d high-frequency operations (addFirst, addLast, pollFirst)...%n", opsCount);

        List<BenchmarkResult> qResults = new ArrayList<>();

        // ArrayDeque
        UpNextQueue arrayDequeQueue = new UpNextQueue();
        qResults.add(BenchmarkRunner.measure("ArrayDeque (UpNext)", "Queue", opsCount, 5,
                () -> {
                    for (int i = 0; i < opsCount; i++) {
                        Song s = createSong(i);
                        if (i % 3 == 0) arrayDequeQueue.addFirst(s);
                        else arrayDequeQueue.addLast(s);
                        if (i % 2 == 0) arrayDequeQueue.pollNext();
                    }
                }, 0, "Circular ring buffer, amortized O(1), 0 node allocations"));

        // LinkedList as Deque
        LinkedList<Song> linkedListQueue = new LinkedList<>();
        qResults.add(BenchmarkRunner.measure("LinkedList (UpNext)", "Queue", opsCount, 5,
                () -> {
                    for (int i = 0; i < opsCount; i++) {
                        Song s = createSong(i);
                        if (i % 3 == 0) linkedListQueue.addFirst(s);
                        else linkedListQueue.addLast(s);
                        if (i % 2 == 0) linkedListQueue.pollFirst();
                    }
                }, opsCount, "Doubly linked nodes, heavy GC pressure, pointer overhead"));

        // ArrayList (simulating queue with add(0) and remove(0))
        ArrayList<Song> arrayListQueue = new ArrayList<>();
        int alOps = 2_000; // Capped due to O(N^2) total cost
        qResults.add(BenchmarkRunner.measure("ArrayList (Naive Queue)", "Queue", alOps, 3,
                () -> {
                    for (int i = 0; i < alOps; i++) {
                        Song s = createSong(i);
                        if (i % 3 == 0) arrayListQueue.add(0, s);
                        else arrayListQueue.add(s);
                        if (i % 2 == 0 && !arrayListQueue.isEmpty()) arrayListQueue.remove(0);
                    }
                }, 0, "O(n) per front operation, disastrous for queues"));

        OutputFormatter.printBenchmarkTable(qResults);

        List<String> labels = List.of("ArrayDeque", "LinkedList");
        List<Double> times = List.of(qResults.get(0).getAvgMillis(), qResults.get(1).getAvgMillis());
        OutputFormatter.printBarChart("Queue Processing Time for 50k Ops (ms)", labels, times, "ms");
    }

    private static void printTheoreticalOverview() {
        System.out.println("THEORETICAL ANALYSIS & MEMORY PROFILES:");
        System.out.println("  * ArrayList: Contiguous Object[] array. 4 or 8 bytes per element reference (CompressedOOPs).");
        System.out.println("    Superb hardware prefetching and CPU cache line locality. Fast O(1) random access.");
        System.out.println("  * LinkedList: Doubly linked list. Each element requires a Node object (24 bytes header +");
        System.out.println("    item ref + next ref + prev ref = 24-32 bytes overhead per element). Scattered across heap.");
        System.out.println("  * ArrayDeque: Contiguous circular array with head/tail bitmask pointers. Zero Node objects.");
    }

    private static void printComplexityAnalysis() {
        OutputFormatter.printSection("Big-O Complexity & Space Trade-off Matrix");
        List<String> headers = List.of("Operation", "ArrayList", "LinkedList", "ArrayDeque", "Plain Array");
        List<List<String>> rows = List.of(
                List.of("Add at End", "O(1) amortized", "O(1)", "O(1) amortized", "O(1) amortized"),
                List.of("Insert at Front", "O(n) [arraycopy]", "O(1)", "O(1) amortized", "O(n) [arraycopy]"),
                List.of("Remove from Front", "O(n) [arraycopy]", "O(1)", "O(1) amortized", "O(n) [arraycopy]"),
                List.of("Insert in Middle", "O(n) [arraycopy]", "O(n) [O(n) walk + O(1)]", "N/A", "O(n) [arraycopy]"),
                List.of("Get k-th Element", "O(1) [instant]", "O(n) [traversal]", "O(1) [if indexed]", "O(1) [instant]"),
                List.of("Iterate Whole List", "O(n) [Cache friendly]", "O(n) [Cache misses]", "O(n)", "O(n) [Max cache hits]"),
                List.of("Memory / Element", "4-8 bytes (ref)", "24-32 bytes (Node)", "4-8 bytes (ref)", "4-8 bytes (ref)")
        );
        OutputFormatter.printTable(headers, rows);

        OutputFormatter.printSection("Architectural Operating Boundary Recommendation");
        System.out.println("WHEN IS ArrayList THE APPROPRIATE ENGINEERING CHOICE?");
        System.out.println("  1. General playlists where reads, random access, and iterations dominate (95%+ of Spotify/Apple Music use cases).");
        System.out.println("  2. Appending tracks to the end is O(1) amortized and extremely fast.");
        System.out.println("  3. Contiguous memory layout enables CPU L1/L2/L3 cache prefetching; iteration is 5x-10x faster than LinkedList.");
        System.out.println("\nWHEN TO STOP RECOMMENDING ArrayList?");
        System.out.println("  1. When requirements mandate frequent insertions and deletions at index 0 or near the head");
        System.out.println("     on large collections (N > 50,000), because System.arraycopy must shift all remaining elements.");
        System.out.println("  2. BUT DO NOT SWITCH TO LinkedList! Switch to ArrayDeque for FIFO/LIFO/double-ended queues,");
        System.out.println("     or a B-Tree / Gap Buffer / TreeList for general-purpose indexed editing.");
    }

    public static void main(String[] args) {
        runAll();
    }
}
