package assignment2.pharmacy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Pharmacy inventory backed by LinkedHashMap.
 * - Delivers O(1) high-speed daytime lookups.
 * - Naturally produces chronological insertion-order reports via its internal doubly-linked list.
 * - Code-order report is produced with an evening sort O(n log n).
 */
public class LinkedHashMapPharmacy implements PharmacyInventory {
    private final Map<String, Medicine> stock = new LinkedHashMap<>();

    @Override
    public void addMedicine(Medicine medicine) {
        if (medicine == null) throw new IllegalArgumentException("Medicine cannot be null");
        stock.put(medicine.getCode(), medicine);
    }

    @Override
    public Medicine lookup(String code) {
        return stock.get(code);
    }

    @Override
    public List<Medicine> generateCodeOrderReport() {
        List<Medicine> list = new ArrayList<>(stock.values());
        Collections.sort(list);
        return list;
    }

    @Override
    public List<Medicine> generateChronologicalReport() {
        // Naturally maintains insertion order
        return new ArrayList<>(stock.values());
    }

    @Override
    public String getImplementationName() {
        return "LinkedHashMap (Hash Table + Doubly-Linked List)";
    }

    @Override
    public int size() {
        return stock.size();
    }
}
