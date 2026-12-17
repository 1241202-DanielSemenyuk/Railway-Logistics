package spatialQuerying.trees;

import java.util.List;
import java.util.Map;

/**
 * Interface that defines the structure and operations of a Binary Search Tree (BST).
 *
 * @param <T> the type of elements stored in the tree
 */
public interface BSTInterface<T> {

    /**
     * Checks if the tree is empty.
     *
     * @return true if the tree has no nodes, false otherwise
     */
    boolean isEmpty();

    /**
     * Inserts an element into the tree.
     * If an equivalent element already exists (per the comparator),
     * it is added to the node's list.
     *
     * @param element the element to be stored
     */
    void insert(T element);

    /**
     * Removes the node containing the specified element.
     * Requires an element instance (potentially a dummy) matching the comparator criteria.
     *
     * @param element the element defining the node to be removed
     */
    void remove(T element);

    /**
     * Returns the number of nodes in the tree.
     *
     * @return the size of the tree
     */
    int size();

    /**
     * Returns the height of the tree.
     * The height of an empty tree is typically defined as -1.
     *
     * @return the height of the tree
     */
    int height();

    /**
     * Retrieves the value of the node with the smallest element.
     *
     * @return the smallest element in the tree
     */
    T smallestElement();

    /**
     * Returns an iterable collection of values in in-order traversal.
     *
     * @return an iterable collection of values in in-order
     */
    Iterable<T> inOrder();

    /**
     * Returns an iterable collection of values in pre-order traversal.
     *
     * @return an iterable collection of values in pre-order
     */
    Iterable<T> preOrder();

    /**
     * Returns an iterable collection of values in post-order traversal.
     *
     * @return an iterable collection of values in post-order
     */
    Iterable<T> postOrder();

    /**
     * Returns a map of nodes grouped by their level in the tree.
     * The key is the level (root = 0), and the value is a list of values at that level.
     *
     * @return a map of levels to lists of node values
     */
    Map<Integer, List<T>> nodesByLevel();
}