package assignment2.pharmacy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Pharmacy inventory backed by HashMap.
 * - Provides high-speed O(1) daytime lookups.
 * - Fails to preserve insertion order natively (chronological report impossible without external tracking).
 * - Code-order report requires manual O(n log n) sorting pass.
 */
public class HashMapPharmacy implements PharmacyInventory {
    private final Map<String, Medicine> stock = new HashMap<>();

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
        // Extra work: dump to list and sort O(n log n)
        List<Medicine> list = new ArrayList<>(stock.values());
        Collections.sort(list);
        return list;
    }

    @Override
    public List<Medicine> generateChronologicalReport() {
        // HashMap provides NO insertion order guarantee; this returns arbitrary bucket order!
        return new ArrayList<>(stock.values());
    }

    @Override
    public String getImplementationName() {
        return "HashMap (Hash Table)";
    }

    @Override
    public int size() {
        return stock.size();
    }
}
