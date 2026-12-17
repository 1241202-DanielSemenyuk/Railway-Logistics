package spatialQuerying.trees.KDTree;

import java.util.List;

/**
 * Represents a standard node in a KD-Tree.
 *
 * @param <E> the type of elements stored in the node
 */
public class KDNode<E> {

    /** Coordinates of the node in 2D space */
    final Point2D coordinates;

    /** Data stored in the node */
    final NodeData<E> data;

    /** Height of the node in the tree */
    int height;

    /** Left child of the node */
    KDNode<E> left;

    /** Right child of the node */
    KDNode<E> right;

    /**
     * Constructs a KDNode with the given coordinates and initial elements.
     *
     * @param point the coordinates of the node
     * @param elements the initial elements stored in the node
     */
    KDNode(Point2D point, List<E> elements) {
        this.coordinates = point;
        this.data = new NodeData<>(elements);
        height = 0;
    }

    /**
     * Adds a new element to the node.
     *
     * @param element the element to add
     */
    void addElement(E element) {
        this.data.addElement(element);
    }

    /**
     * Returns a list of all elements stored in the node.
     *
     * @return a new list containing all elements
     */
    public List<E> getAllElements() {
        return this.data.getAllElements();
    }

    /**
     * Returns the x-coordinate of the node.
     *
     * @return the x-coordinate
     */
    public double getX() {
        return coordinates.getX();
    }

    /**
     * Returns the y-coordinate of the node.
     *
     * @return the y-coordinate
     */
    public double getY() {
        return coordinates.getY();
    }

    /**
     * Updates the height of the node based on the heights of its children.
     * The height of a leaf node is 0.
     */
    public void updateHeight() {
        int leftHeight = left == null ? -1 : left.height;
        int rightHeight = right == null ? -1 : right.height;

        this.height = 1 + Math.max(leftHeight, rightHeight);
    }

    public KDNode<E> getLeft(){
        return left;
    }

    public KDNode<E> getRight(){
        return right;
    }
}
