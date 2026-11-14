package assignment2.pharmacy;

import java.util.Objects;

/**
 * Domain entity representing a medicine item in the hospital pharmacy inventory.
 */
public final class Medicine implements Comparable<Medicine> {
    private final String code;
    private final String name;
    private final int stockQuantity;
    private final double unitPrice;
    private final String batchNumber;

    public Medicine(String code, String name, int stockQuantity, double unitPrice, String batchNumber) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Medicine code cannot be null or blank");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Medicine name cannot be null or blank");
        }
        if (stockQuantity < 0) {
            throw new IllegalArgumentException("Stock quantity cannot be negative");
        }
        this.code = code.trim();
        this.name = name.trim();
        this.stockQuantity = stockQuantity;
        this.unitPrice = Math.max(0.0, unitPrice);
        this.batchNumber = Objects.requireNonNullElse(batchNumber, "BATCH-STD");
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public String getBatchNumber() {
        return batchNumber;
    }

    @Override
    public int compareTo(Medicine o) {
        return this.code.compareTo(o.code);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Medicine)) return false;
        Medicine medicine = (Medicine) o;
        return code.equals(medicine.code);
    }

    @Override
    public int hashCode() {
        return code.hashCode();
    }

    @Override
    public String toString() {
        return String.format("[%s] %-20s (Stock: %,d | $%.2f)", code, name, stockQuantity, unitPrice);
    }
}
