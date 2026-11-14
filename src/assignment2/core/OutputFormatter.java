package assignment2.core;

import java.util.ArrayList;
import java.util.List;

/**
 * Utility for formatting console output with elegant Unicode/ASCII borders,
 * tabular data alignment, and visual performance bar graphs.
 */
public final class OutputFormatter {

    private OutputFormatter() {}

    public static void printBanner(String title, String subtitle) {
        int width = 80;
        String border = "=".repeat(width);
        System.out.println("\n" + border);
        System.out.println(centerText(title, width));
        if (subtitle != null && !subtitle.isBlank()) {
            System.out.println(centerText(subtitle, width));
        }
        System.out.println(border + "\n");
    }

    public static void printSection(String sectionTitle) {
        System.out.println("\n--- [ " + sectionTitle + " ] " + "-".repeat(Math.max(4, 74 - sectionTitle.length())));
    }

    public static void printTable(List<String> headers, List<List<String>> rows) {
        if (headers == null || headers.isEmpty()) return;

        int cols = headers.size();
        int[] colWidths = new int[cols];

        for (int c = 0; c < cols; c++) {
            colWidths[c] = headers.get(c).length();
        }

        for (List<String> row : rows) {
            for (int c = 0; c < Math.min(cols, row.size()); c++) {
                String val = row.get(c) == null ? "" : row.get(c);
                if (val.length() > colWidths[c]) {
                    colWidths[c] = val.length();
                }
            }
        }

        // Add padding
        for (int c = 0; c < cols; c++) {
            colWidths[c] += 2;
        }

        // Print header separator
        printBorder(colWidths, "+", "-");
        // Print header
        printRow(headers, colWidths);
        printBorder(colWidths, "+", "=");

        // Print rows
        for (List<String> row : rows) {
            printRow(row, colWidths);
        }
        printBorder(colWidths, "+", "-");
    }

    public static void printBenchmarkTable(List<BenchmarkResult> results) {
        List<String> headers = List.of(
                "Approach / Operation",
                "Workload",
                "Avg Time",
                "Est. Objects",
                "Mem Delta",
                "Notes"
        );

        List<List<String>> rows = new ArrayList<>();
        for (BenchmarkResult res : results) {
            rows.add(List.of(
                    res.getOperationName(),
                    String.valueOf(res.getWorkloadSize()),
                    res.getFormattedTime(),
                    res.getEstimatedIntermediateObjects() > 0 ? String.format("%,d", res.getEstimatedIntermediateObjects()) : "N/A",
                    res.getFormattedMemory(),
                    res.getNotes()
            ));
        }

        printTable(headers, rows);
    }

    public static void printBarChart(String title, List<String> labels, List<Double> values, String unit) {
        System.out.println("\n[Visual Performance Chart: " + title + " (" + unit + ")]");
        double maxVal = 0.0;
        for (double v : values) {
            if (v > maxVal) maxVal = v;
        }
        if (maxVal == 0.0) maxVal = 1.0;

        int maxLabelLen = 0;
        for (String label : labels) {
            if (label.length() > maxLabelLen) maxLabelLen = label.length();
        }

        int maxBarWidth = 40;
        for (int i = 0; i < labels.size(); i++) {
            String label = labels.get(i);
            double val = values.get(i);
            int barLength = (int) Math.round((val / maxVal) * maxBarWidth);
            String bar = "#".repeat(Math.max(1, barLength));
            System.out.printf("%-" + (maxLabelLen + 2) + "s | %-40s  (%.2f %s)%n", label, bar, val, unit);
        }
        System.out.println();
    }

    private static void printRow(List<String> items, int[] widths) {
        StringBuilder sb = new StringBuilder("|");
        for (int i = 0; i < widths.length; i++) {
            String val = i < items.size() && items.get(i) != null ? items.get(i) : "";
            sb.append(String.format(" %-" + (widths[i] - 1) + "s|", val));
        }
        System.out.println(sb);
    }

    private static void printBorder(int[] widths, String joint, String fill) {
        StringBuilder sb = new StringBuilder(joint);
        for (int w : widths) {
            sb.append(fill.repeat(w)).append(joint);
        }
        System.out.println(sb);
    }

    private static String centerText(String text, int width) {
        if (text == null) return " ".repeat(width);
        int pad = (width - text.length()) / 2;
        if (pad <= 0) return text;
        return " ".repeat(pad) + text + " ".repeat(width - text.length() - pad);
    }
}
