package assignment2.dedup;

import java.util.HashSet;
import java.util.Set;

/**
 * Exact implementation of the "Complete the Code" program from Page 7 of the assignment briefing.
 * Demonstrates the deduplication of scanned student cards using HashSet.
 *
 * Output before completing TODO 1:
 * Unique students: 3  (Duplicates erroneously admitted because default hashCode differed)
 *
 * Expected Output after completing TODO 1:
 * Unique students: 2  (Correct deduplication)
 */
public class Attendance {

    public static void main(String[] args) {
        Set<Student> present = new HashSet<>();
        present.add(new Student("192311001", "Arun")); // scanned at Gate 1
        present.add(new Student("192311002", "Divya"));
        present.add(new Student("192311001", "Arun")); // scanned again at Gate 3

        System.out.println("Unique students: " + present.size());
    }
}
