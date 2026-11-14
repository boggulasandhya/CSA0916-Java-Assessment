package assignment2.playlist;

import java.util.Arrays;
import java.util.Objects;

/**
 * Alternative Concept Implementation: Plain array storage with manual shifting.
 * Directly demonstrates how ArrayList operates under the hood using System.arraycopy,
 * and contrasts cache locality and memory overhead against LinkedList nodes.
 */
public class PlainArrayPlaylist {
    private Song[] elements;
    private int size;

    @SuppressWarnings("unchecked")
    public PlainArrayPlaylist(int initialCapacity) {
        this.elements = new Song[Math.max(10, initialCapacity)];
        this.size = 0;
    }

    public PlainArrayPlaylist() {
        this(10);
    }

    private void ensureCapacity(int minCapacity) {
        if (minCapacity > elements.length) {
            int newCap = Math.max(minCapacity, elements.length + (elements.length >> 1));
            elements = Arrays.copyOf(elements, newCap);
        }
    }

    /**
     * Appends song to end. Amortized O(1).
     */
    public void add(Song song) {
        Objects.requireNonNull(song);
        ensureCapacity(size + 1);
        elements[size++] = song;
    }

    /**
     * Inserts song at index, shifting elements with System.arraycopy.
     * Time Complexity: O(n) due to element shifting.
     */
    public void add(int index, Song song) {
        if (index < 0 || index > size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
        Objects.requireNonNull(song);
        ensureCapacity(size + 1);
        int numMoved = size - index;
        if (numMoved > 0) {
            System.arraycopy(elements, index, elements, index + 1, numMoved);
        }
        elements[index] = song;
        size++;
    }

    /**
     * Removes song at index, shifting remaining elements left.
     * Time Complexity: O(n).
     */
    public Song remove(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
        Song oldValue = elements[index];
        int numMoved = size - index - 1;
        if (numMoved > 0) {
            System.arraycopy(elements, index + 1, elements, index, numMoved);
        }
        elements[--size] = null; // Clear to prevent memory leak
        return oldValue;
    }

    /**
     * Direct pointer arithmetic index access. Strict O(1).
     */
    public Song get(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
        return elements[index];
    }

    public int size() {
        return size;
    }
}
