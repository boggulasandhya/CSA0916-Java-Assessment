package assignment2.playlist;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Production-ready "Up Next" queue implementation powered by ArrayDeque.
 * Exploits a circular ring buffer with head and tail pointers to achieve
 * strict O(1) amortized insertions and removals at both ends without node allocations.
 */
public class UpNextQueue {
    private final Deque<Song> queue;

    public UpNextQueue() {
        this.queue = new ArrayDeque<>();
    }

    public UpNextQueue(int initialCapacity) {
        this.queue = new ArrayDeque<>(Math.max(16, initialCapacity));
    }

    /**
     * Inserts a high-priority song immediately at the front ("Play Next").
     * Time Complexity: O(1) amortized.
     */
    public void addFirst(Song song) {
        if (song == null) throw new IllegalArgumentException("Song cannot be null");
        queue.addFirst(song);
    }

    /**
     * Appends a song to the end of the Up Next queue ("Queue to End").
     * Time Complexity: O(1) amortized.
     */
    public void addLast(Song song) {
        if (song == null) throw new IllegalArgumentException("Song cannot be null");
        queue.addLast(song);
    }

    /**
     * Removes and returns the next song to play.
     * Time Complexity: O(1).
     */
    public Song pollNext() {
        return queue.pollFirst();
    }

    /**
     * Retrieves the next song without removing it.
     */
    public Song peekNext() {
        return queue.peekFirst();
    }

    /**
     * Retrieves the last queued song without removing it.
     */
    public Song peekLast() {
        return queue.peekLast();
    }

    public int size() {
        return queue.size();
    }

    public boolean isEmpty() {
        return queue.isEmpty();
    }

    public void clear() {
        queue.clear();
    }

    public List<Song> getSnapshot() {
        return new ArrayList<>(queue);
    }
}
