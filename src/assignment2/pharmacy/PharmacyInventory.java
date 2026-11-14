package assignment2.pharmacy;

import java.util.List;

/**
 * Contract for hospital pharmacy stock management and reporting operations.
 */
public interface PharmacyInventory {
    /**
     * Adds a medicine into the pharmacy inventory.
     */
    void addMedicine(Medicine medicine);

    /**
     * Looks up medicine by unique medicine code.
     */
    Medicine lookup(String code);

    /**
     * Generates evening report of all medicines ordered alphabetically by medicine code.
     */
    List<Medicine> generateCodeOrderReport();

    /**
     * Generates evening report of all medicines in the exact chronological order of addition.
     */
    List<Medicine> generateChronologicalReport();

    /**
     * Returns the name of the underlying data structure implementation.
     */
    String getImplementationName();

    /**
     * Returns total item count in stock.
     */
    int size();
}
