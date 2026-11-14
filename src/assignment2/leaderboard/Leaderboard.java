package assignment2.leaderboard;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Highly reusable generic ranking component.
 *
 * Generic Design Highlights:
 * 1. Bounded Type & Wildcard Comparator<? super T>:
 *    Follows Joshua Bloch's PECS principle (Producer Extends, Consumer Super).
 *    Because the comparator CONSUMES instances of T to compare them, it accepts
 *    any comparator defined on T or any superclass of T (e.g., Comparator<Object> or Comparator<Entity>).
 * 2. Wildcard Collection<? extends T>:
 *    Allows bulk loading from collections of any subtype of T (PRODUCER EXTENDS).
 * 3. Immutability & Defensive Copying:
 *    ranking() returns a freshly allocated sorted copy, guaranteeing that internal state
 *    and admission sequence remain unmodified.
 */
public class Leaderboard<T> {
    private final List<T> items = new ArrayList<>();
    private final Comparator<? super T> order;

    public Leaderboard(Comparator<? super T> order) {
        this.order = Objects.requireNonNull(order, "Ranking comparator must not be null");
    }

    public void add(T item) {
        if (item == null) throw new IllegalArgumentException("Item cannot be null");
        items.add(item);
    }

    /**
     * Demonstrates wildcard List<? extends T> allowing any collection of subtypes to be ingested.
     */
    public void addAll(Collection<? extends T> incoming) {
        if (incoming != null) {
            for (T item : incoming) {
                add(item);
            }
        }
    }

    /**
     * Returns a new sorted copy of items using order, without modifying the internal list.
     */
    public List<T> ranking() {
        // Defensive copy ensuring original insertion list is never mutated
        List<T> sortedCopy = new ArrayList<>(this.items);
        sortedCopy.sort(this.order);
        return sortedCopy;
    }

    public int size() {
        return items.size();
    }

    public List<T> getRawItemsSnapshot() {
        return new ArrayList<>(this.items);
    }
}
