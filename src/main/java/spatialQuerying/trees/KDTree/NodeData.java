package spatialQuerying.trees.KDTree;

import java.util.LinkedList;
import java.util.List;

/**
 * Holds the data stored in a KDTree node.
 *
 * @param <E> the type of elements stored in the node
 */
class NodeData<E> {
    private final List<E> elements;

    /**
     * Constructs a NodeData object with an initial list of elements.
     *
     * @param elements the initial elements to store in the node
     */
    NodeData(List<E> elements) {
        this.elements = new LinkedList<>(elements);
    }

    /**
     * Adds a new element to the node's list of elements.
     *
     * @param element the element to add
     */
    void addElement(E element) {
        this.elements.add(element);
    }

    /**
     * Returns a copy of all elements stored in the node.
     *
     * @return a new list containing all elements
     */
    public List<E> getAllElements() {
        return new LinkedList<>(elements);
    }
}
