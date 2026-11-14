package assignment2.leaderboard;

import java.util.Comparator;

/**
 * Diagnostic class demonstrating dangerous and broken comparison anti-patterns
 * that violate the general Comparator contract.
 */
public class FaultyComparators {

    /**
     * DANGEROUS ANTI-PATTERN 1: Subtraction Comparison.
     * Often written by junior developers: (a, b) -> b - a.
     * Severe Bug: Subject to 32-bit signed two's complement integer overflow!
     * When comparing a large positive value against Integer.MIN_VALUE, the subtraction
     * overflows and produces an inverted result, corrupting sorting invariants.
     */
    public static final Comparator<Team> FAULTY_SUBTRACTION = (t1, t2) -> (t2.points - t1.points);

    /**
     * DANGEROUS ANTI-PATTERN 2: Incomplete Tie-Breaker.
     * Only compares points. Equal points return 0, leaving goal difference and names unsorted.
     * In an unstable context, teams with identical points are arbitrarily reordered.
     */
    public static final Comparator<Team> INCOMPLETE_TIE_BREAKER = Comparator.comparingInt((Team t) -> t.points).reversed();

    /**
     * PRODUCTION-GRADE CORRECT COMPARATOR CHAIN:
     * 1. Primary: Points (Descending / High first)
     * 2. Secondary: Goal Difference (Descending / High first)
     * 3. Tertiary: Team Name (Ascending / Alphabetical A-Z)
     *
     * Uses Integer.compare() implicitly via comparingInt, preventing integer overflow.
     */
    public static final Comparator<Team> CANONICAL_CHAIN = Comparator
            .comparingInt((Team t) -> t.points).reversed()
            .thenComparing(Comparator.comparingInt((Team t) -> t.goalDiff).reversed())
            .thenComparing(t -> t.name);
}
