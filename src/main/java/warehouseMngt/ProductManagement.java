package warehouseMngt;

import model.*;
import java.util.*;

/**
 * Generic product management index that maps an identifier (e.g., SKU) to a priority queue of values.
 * <p>
 * In this project it is used to index Boxes per SKU and retrieve them according to their natural order
 * via peek/poll operations, aiding allocation and dispatch flows.
 * </p>
 *
 * @param <T> The type stored per identifier. Must be Comparable when used with the default PriorityQueue.
 * @since 1.0
 */
public class ProductManagement<T> {

    private Map<String, PriorityQueue<T>> products;

    /**
     * Constructs an empty product management index.
     */
    public ProductManagement() {
        products = new HashMap<>();
    }
    

    /**
     * Adds a value under the given identifier, creating a new priority queue when necessary.
     * @param identifier logical key (e.g., SKU)
     * @param value value to insert in the queue for the identifier
     */
    public void add(String identifier, T value) {
        if(products.containsKey(identifier)){
            products.get(identifier).add(value);
        }else {
            PriorityQueue<T> pq = new PriorityQueue<>();
            pq.add(value);
            products.put(identifier, pq);
        }
    }

    /**
     * Removes and returns the head of the queue for the given identifier, or null if none exists.
     * @param identifier identifier whose queue head should be removed
     * @return removed element or null
     */
    public T remove(String identifier) {

        if (!products.containsKey(identifier)) {
            return null;
        }

        return products.get(identifier).poll();

    }

    /**
     * Returns (without removing) the head element for the given identifier, or null if none.
     * @param identifier identifier to peek
     * @return head element or null
     */
    public T peek(String identifier) {
        return products.get(identifier).peek();
    }

    /**
     * Helper to remove from a provided queue safely.
     * @param pq queue to poll from (may be null)
     * @return removed element or null
     */
    private T removeFromQueue(PriorityQueue<T> pq) {
        if (pq == null) {
            return null; // Return null if the queue does not exist
        }
        return pq.poll();

    }

    /**
     * Builds a string containing all values across all queues, one per line.
     * @return concatenated string of values
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        for (PriorityQueue<T> queue : products.values()) {
            for (T value : queue) {
                sb.append(value).append("\n");
            }
        }

        return sb.toString();
    }
}
