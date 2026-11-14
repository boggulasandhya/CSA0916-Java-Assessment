package assignment2.pharmacy;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * Alternative Concept: Sorted Array inventory searched with Arrays.binarySearch().
 * - Lookup: O(log n) via binary search with excellent spatial cache locality.
 * - Insertion: O(n) due to finding the insertion point and shifting array elements.
 * - Code-order report: O(n) direct sweep (already sorted).
 * - Chronological report: Impossible without storing an arrival timestamp per item.
 */
public class SortedArrayPharmacy implements PharmacyInventory {
    private Medicine[] array;
    private int size;

    public SortedArrayPharmacy(int capacity) {
        this.array = new Medicine[Math.max(16, capacity)];
        this.size = 0;
    }

    public SortedArrayPharmacy() {
        this(16);
    }

    @Override
    public void addMedicine(Medicine medicine) {
        Objects.requireNonNull(medicine);
        if (size >= array.length) {
            array = Arrays.copyOf(array, array.length * 2);
        }

        // Binary search for insertion index
        int low = 0;
        int high = size - 1;
        int insertIndex = size;

        while (low <= high) {
            int mid = (low + high) >>> 1;
            int cmp = array[mid].getCode().compareTo(medicine.getCode());
            if (cmp < 0) {
                low = mid + 1;
            } else if (cmp > 0) {
                insertIndex = mid;
                high = mid - 1;
            } else {
                // Key already exists, replace
                array[mid] = medicine;
                return;
            }
        }
        insertIndex = low;

        // Shift elements right: O(n)
        int numMoved = size - insertIndex;
        if (numMoved > 0) {
            System.arraycopy(array, insertIndex, array, insertIndex + 1, numMoved);
        }
        array[insertIndex] = medicine;
        size++;
    }

    @Override
    public Medicine lookup(String code) {
        int low = 0;
        int high = size - 1;
        while (low <= high) {
            int mid = (low + high) >>> 1;
            int cmp = array[mid].getCode().compareTo(code);
            if (cmp < 0) {
                low = mid + 1;
            } else if (cmp > 0) {
                high = mid - 1;
            } else {
                return array[mid];
            }
        }
        return null;
    }

    @Override
    public List<Medicine> generateCodeOrderReport() {
        List<Medicine> list = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            list.add(array[i]);
        }
        return list;
    }

    @Override
    public List<Medicine> generateChronologicalReport() {
        // Lost original insertion sequence; returns code-sorted order
        return generateCodeOrderReport();
    }

    @Override
    public String getImplementationName() {
        return "Sorted Array (Arrays.binarySearch)";
    }

    @Override
    public int size() {
        return size;
    }
}
