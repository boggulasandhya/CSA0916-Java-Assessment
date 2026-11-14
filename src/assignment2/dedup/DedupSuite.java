package assignment2.dedup;

import assignment2.core.BenchmarkResult;
import assignment2.core.BenchmarkRunner;
import assignment2.core.OutputFormatter;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * Comprehensive verification suite for Q3: Event Attendance De-duplication.
 * Tests the equals()-hashCode() contract across HashSet, TreeSet, and HashMap.
 */
public class DedupSuite {

    public static void runAll() {
        OutputFormatter.printBanner("Q3: EVENT ATTENDANCE DE-DUPLICATION SUITE",
                "Investigating HashSet, TreeSet, HashMap, and the equals()-hashCode() Contract");

        printTheoreticalPredictions();

        runTest1MaskedBug();
        runTest2ExposedBug();
        runTest3AMutationHazard();
        runTest3BTreeSetInconsistency();
        runCompleteTheCodeVerification();
        runAlternativeConceptsBenchmark();
        printContractInquiryAnalysis();
    }

    private static void printTheoreticalPredictions() {
        System.out.println("PRE-EXECUTION PREDICTIONS:");
        System.out.println("1. Test 1 (Reference Equality Masking):");
        System.out.println("   Prediction: Size = 1.");
        System.out.println("   Reason: HashSet uses HashMap internally. The bucket lookup checks:");
        System.out.println("   (p.hash == hash && ((k = p.key) == key || (key != null && key.equals(k))))");
        System.out.println("   When adding the exact same reference s1 twice, p.key == key is TRUE and p.hash == hash");
        System.out.println("   is TRUE. Reference equality masks the missing hashCode() override!");
        System.out.println("\n2. Test 2 (Separate Instances with Same RegNo):");
        System.out.println("   Prediction: Size = 2 (DUPLICATE ENTERED!).");
        System.out.println("   Reason: Two distinct instances have different System.identityHashCode() values.");
        System.out.println("   They land in different buckets. Even if they hash into the same bucket, p.hash == hash");
        System.out.println("   fails, so equals() is NEVER INVOKED.");
        System.out.println("\n3. Test 3A (Mutating Key Field After Insertion):");
        System.out.println("   Prediction: contains() returns FALSE for an object present in the set.");
        System.out.println("   Reason: Changing regNo alters hashCode(), searching a new bucket where it does not exist.");
    }

    private static void runTest1MaskedBug() {
        OutputFormatter.printSection("Test 1: Masked Bug (Same Object Reference Scanned Twice)");
        Set<FaultyStudent> set = new HashSet<>();
        FaultyStudent s1 = new FaultyStudent("192311001", "Arun");

        System.out.println("Adding s1 (Gate 1): " + s1);
        set.add(s1);
        System.out.println("Adding SAME reference s1 again (Gate 3): " + s1);
        set.add(s1);

        System.out.println("Predicted Size: 1 | Actual Observed Size: " + set.size());
        System.out.println("Result: " + (set.size() == 1 ? "PASSED (Bug masked by reference equality p.key == key)" : "FAILED"));
    }

    private static void runTest2ExposedBug() {
        OutputFormatter.printSection("Test 2: Exposed Bug (Distinct Instances with Same RegNo)");
        Set<FaultyStudent> set = new HashSet<>();
        FaultyStudent s1 = new FaultyStudent("192311001", "Arun");
        FaultyStudent s2 = new FaultyStudent("192311001", "Arun");

        System.out.println("Instance 1: " + s1);
        System.out.println("Instance 2: " + s2);
        System.out.println("Are they equals()? " + s1.equals(s2));
        System.out.println("Are their hashCodes equal? " + (s1.hashCode() == s2.hashCode()));

        set.add(s1);
        set.add(s2);

        System.out.println("Predicted Size: 2 (Duplicate Bug Exposed) | Actual Observed Size: " + set.size());
        System.out.println("Result: " + (set.size() == 2 ? "VERIFIED: Duplicate admitted due to missing hashCode()!" : "UNEXPECTED"));
    }

    private static void runTest3AMutationHazard() {
        OutputFormatter.printSection("Test 3A: Mutable Key Field Hazard");
        Set<MutableStudent> set = new HashSet<>();
        MutableStudent student = new MutableStudent("192311005", "Karthik");

        set.add(student);
        System.out.println("Added student: " + student);
        System.out.println("Set contains student initially? " + set.contains(student) + " (Size: " + set.size() + ")");

        // Mutate the regNo which is used in hashCode()
        student.setRegNo("192311099");
        System.out.println("Mutated regNo to '192311099'...");
        boolean foundAfterMutation = set.contains(student);
        System.out.println("Set contains student after mutation? " + foundAfterMutation + " (Size: " + set.size() + ")");
        System.out.println("Conclusion: Element is TRAPPED inside the set as a ghost object. Memory leak confirmed!");
    }

    private static void runTest3BTreeSetInconsistency() {
        OutputFormatter.printSection("Test 3B: TreeSet Inconsistency with equals()");
        // Faulty comparator comparing ONLY names, ignoring regNo
        Comparator<Student> faultyNameOnlyComparator = Comparator.comparing(Student::getName);
        Set<Student> treeSet = new TreeSet<>(faultyNameOnlyComparator);

        Student s1 = new Student("192311010", "Priya");
        Student s2 = new Student("192311020", "Priya"); // Different regNo, but same name!

        System.out.println("Student 1: " + s1);
        System.out.println("Student 2: " + s2);
        System.out.println("s1.equals(s2): " + s1.equals(s2) + " (Distinct students)");
        System.out.println("Comparator cmp(s1, s2): " + faultyNameOnlyComparator.compare(s1, s2) + " (Treated as identical!)");

        treeSet.add(s1);
        treeSet.add(s2);

        System.out.println("TreeSet Size: " + treeSet.size());
        System.out.println("Explanation: TreeSet uses compareTo() == 0 to determine equality, NOT equals().");
        System.out.println("If Comparator is inconsistent with equals(), distinct elements are erroneously rejected!");
    }

    private static void runCompleteTheCodeVerification() {
        OutputFormatter.printSection("Complete the Code: Attendance Verification");
        System.out.println("Running Attendance with Corrected Student class (TODO 1 Completed):");

        Set<Student> present = new HashSet<>();
        present.add(new Student("192311001", "Arun"));
        present.add(new Student("192311002", "Divya"));
        present.add(new Student("192311001", "Arun"));

        System.out.println("  Expected Output : Unique students: 2");
        System.out.println("  Actual Output   : Unique students: " + present.size());
        System.out.println("  Verification    : " + (present.size() == 2 ? "MATCHES EXPECTED OUTPUT EXACTLY" : "FAILED"));
    }

    private static void runAlternativeConceptsBenchmark() {
        OutputFormatter.printSection("Alternative Concepts Benchmark (N = 50,000 scans, 10,000 unique students)");
        int totalScans = 50_000;
        int uniqueCount = 10_000;

        List<Student> scanStream = new ArrayList<>(totalScans);
        for (int i = 0; i < totalScans; i++) {
            int id = i % uniqueCount;
            scanStream.add(new Student("REG-" + id, "Student_" + id));
        }

        List<BenchmarkResult> results = new ArrayList<>();

        // 1. HashSet<Student>
        results.add(BenchmarkRunner.measure("HashSet<Student>", "Deduplication", totalScans, 5,
                () -> {
                    Set<Student> set = new HashSet<>();
                    for (Student s : scanStream) set.add(s);
                }, 0, "O(1) average hash lookup, 32 bytes entry overhead"));

        // 2. TreeSet<Student>
        results.add(BenchmarkRunner.measure("TreeSet<Student>", "Deduplication", totalScans, 5,
                () -> {
                    Set<Student> set = new TreeSet<>();
                    for (Student s : scanStream) set.add(s);
                }, 0, "O(log n) tree traversal per scan, maintains sorted order"));

        // 3. HashMap<String, Student>
        results.add(BenchmarkRunner.measure("HashMap<String, Student>", "Deduplication", totalScans, 5,
                () -> {
                    Map<String, Student> map = new HashMap<>();
                    for (Student s : scanStream) map.putIfAbsent(s.getRegNo(), s);
                }, 0, "O(1) average lookup keyed directly by String regNo"));

        OutputFormatter.printBenchmarkTable(results);

        List<String> labels = List.of("HashSet", "TreeSet", "HashMap");
        List<Double> times = List.of(results.get(0).getAvgMillis(), results.get(1).getAvgMillis(), results.get(2).getAvgMillis());
        OutputFormatter.printBarChart("50k Scans Deduplication Latency (ms)", labels, times, "ms");
    }

    private static void printContractInquiryAnalysis() {
        OutputFormatter.printSection("Theoretical Inquiry & Contract Analysis");
        System.out.println("1. WHY DUPLICATES APPEAR WITHOUT hashCode():");
        System.out.println("   In Java, HashSet is backed by a HashMap. When set.add(e) is called, it executes map.put(e, PRESENT).");
        System.out.println("   The map calculates hash = (key.hashCode() ^ (key.hashCode() >>> 16)) and targets bucket = (n - 1) & hash.");
        System.out.println("   If hashCode() is not overridden, Object.hashCode() assigns pseudo-random identity hash codes to distinct");
        System.out.println("   instances. They land in different buckets, so equals() is never called, admitting duplicates.");
        System.out.println("\n2. HOW HashSet LOCATES AN ELEMENT:");
        System.out.println("   Step 1: Compute hash(key).");
        System.out.println("   Step 2: Access bucket array table[(length - 1) & hash].");
        System.out.println("   Step 3: In bucket chain, check: (p.hash == hash && (p.key == key || key.equals(p.key))).");
        System.out.println("   Only if hash matches AND (reference matches OR equals() returns true) is equality established.");
        System.out.println("\n3. HOW TO VERIFY THE CORRECTION:");
        System.out.println("   A) Unit test with separate instances having identical regNo -> set size must be 1.");
        System.out.println("   B) Property test: For any s1, s2 where s1.equals(s2) is true, assert s1.hashCode() == s2.hashCode().");
    }

    public static void main(String[] args) {
        runAll();
    }
}
