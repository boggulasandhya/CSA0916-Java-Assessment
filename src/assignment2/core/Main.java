package assignment2.core;

import assignment2.dedup.DedupSuite;
import assignment2.leaderboard.LeaderboardSuite;
import assignment2.pharmacy.PharmacyBenchmark;
import assignment2.playlist.PlaylistBenchmark;
import assignment2.redesign.RedesignBenchmark;
import assignment2.tickets.TicketBenchmark;
import assignment2.triage.TriageBenchmark;

import java.util.Scanner;

/**
 * Master Console Application Suite for Assignment 2 (CO2 - Strings & Collections).
 * Supports both interactive console navigation and automated non-interactive CLI flags.
 */
public class Main {

    public static void main(String[] args) {
        if (args.length > 0) {
            handleCliFlags(args);
            return;
        }

        runInteractiveMenu();
    }

    private static void handleCliFlags(String[] args) {
        String flag = args[0].toLowerCase();
        switch (flag) {
            case "--all":
            case "-a":
                runAllTasks();
                break;
            case "--q1":
            case "-1":
                TicketBenchmark.runAll();
                break;
            case "--q2":
            case "-2":
                PlaylistBenchmark.runAll();
                break;
            case "--q3":
            case "-3":
                DedupSuite.runAll();
                break;
            case "--q4":
            case "-4":
                PharmacyBenchmark.runAll();
                break;
            case "--q5":
            case "-5":
                LeaderboardSuite.runAll();
                break;
            case "--q6":
            case "-6":
                TriageBenchmark.runAll();
                break;
            case "--q7":
            case "-7":
                RedesignBenchmark.runAll();
                break;
            default:
                System.out.println("Unknown argument: " + flag);
                System.out.println("Usage: java -cp bin assignment2.core.Main [--all | --q1 | --q2 | --q3 | --q4 | --q5 | --q6 | --q7]");
        }
    }

    private static void runInteractiveMenu() {
        Scanner scanner = new Scanner(System.in);
        while (true) {
            OutputFormatter.printBanner("ASSIGNMENT 2: ADVANCED STRINGS & COLLECTIONS SUITE",
                    "Course Outcome CO2 | Enterprise Architecture Edition");

            System.out.println("Select a module to execute:");
            System.out.println("  [1] Q1: Railway e-Ticket Generator (String / StringBuilder / StringBuffer)");
            System.out.println("  [2] Q2: Music Playlist Editor (ArrayList vs LinkedList vs ArrayDeque)");
            System.out.println("  [3] Q3: Event Attendance De-duplication (HashSet / equals-hashCode / TreeSet / HashMap)");
            System.out.println("  [4] Q4: Hospital Pharmacy Stock Lookup (HashMap vs TreeMap vs LinkedHashMap)");
            System.out.println("  [5] Q5: Generic Ranking Component (Leaderboard<T> / Comparator Chains / PECS)");
            System.out.println("  [6] Q6: Hospital Emergency Triage (PriorityQueue / Fairness / Determinism)");
            System.out.println("  [7] Q7: Day-4 Design Challenge (Diagnostic Profiling & O(1) Bucket Queue Redesign)");
            System.out.println("  [8] Run ALL Tasks in Sequence (Full Verification Suite)");
            System.out.println("  [0] Exit Application");
            System.out.print("\nEnter your choice [0-8]: ");

            String input = scanner.hasNextLine() ? scanner.nextLine().trim() : "0";
            System.out.println();

            switch (input) {
                case "1":
                    TicketBenchmark.runAll();
                    break;
                case "2":
                    PlaylistBenchmark.runAll();
                    break;
                case "3":
                    DedupSuite.runAll();
                    break;
                case "4":
                    PharmacyBenchmark.runAll();
                    break;
                case "5":
                    LeaderboardSuite.runAll();
                    break;
                case "6":
                    TriageBenchmark.runAll();
                    break;
                case "7":
                    RedesignBenchmark.runAll();
                    break;
                case "8":
                    runAllTasks();
                    break;
                case "0":
                case "exit":
                case "q":
                    System.out.println("Exiting application suite. Goodbye!");
                    return;
                default:
                    System.out.println("Invalid selection. Please choose an option from 0 to 8.");
            }

            System.out.println("\nPress ENTER to return to main menu...");
            if (scanner.hasNextLine()) {
                scanner.nextLine();
            }
        }
    }

    public static void runAllTasks() {
        OutputFormatter.printBanner("EXECUTING FULL ASSIGNMENT 2 TEST SUITE (Q1 TO Q7)",
                "Total Marks: 50 | Comprehensive Verification Pipeline");

        long startSuite = System.currentTimeMillis();

        TicketBenchmark.runAll();
        PlaylistBenchmark.runAll();
        DedupSuite.runAll();
        PharmacyBenchmark.runAll();
        LeaderboardSuite.runAll();
        TriageBenchmark.runAll();
        RedesignBenchmark.runAll();

        long endSuite = System.currentTimeMillis();
        OutputFormatter.printBanner("ALL TASKS COMPLETED SUCCESSFULLY",
                String.format("Total Suite Runtime: %.2f seconds", (endSuite - startSuite) / 1000.0));
    }
}
