package assignment2.pharmacy;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Pharmacy inventory backed by TreeMap (Red-Black Tree).
 * - Naturally produces alphabetical code-order reports via O(n) in-order traversal.
 * - Incurs logarithmic O(log n) overhead for daytime code lookups and inserts.
 * - Destroys insertion order (chronological report cannot be produced natively).
 */
public class TreeMapPharmacy implements PharmacyInventory {
    private final Map<String, Medicine> stock = new TreeMap<>();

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
        // Naturally sorted by key (code order)
        return new ArrayList<>(stock.values());
    }

    @Override
    public List<Medicine> generateChronologicalReport() {
        // Cannot produce insertion order; keys are sorted strictly by code
        return new ArrayList<>(stock.values());
    }

    @Override
    public String getImplementationName() {
        return "TreeMap (Red-Black Tree)";
    }

    @Override
    public int size() {
        return stock.size();
    }
}
