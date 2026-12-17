package spatialQuerying.trees;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a node in a binary search tree storing a list of values.
 * Key logic is handled externally via Comparators on the values.
 *
 * @param <T> the type of values stored in the node
 */
public class Node<T> {

    public static final int START_HEIGHT = 0;

    /** List of values associated with this node (duplicates according to comparator). */
    private List<T> values;

    /** Left child node. */
    private Node<T> left;

    /** Right child node. */
    private Node<T> right;

    /** Height of this node in the tree. */
    private int height;

    public Node(T value) {
        this.values = new ArrayList<>();
        this.values.add(value);
        this.height = START_HEIGHT;
    }

    /**
     * Gets the representative value for this node (usually the first inserted).
     * Used for structure comparisons.
     * @return the first value in the list
     */
    public T getElement() {
        return values.isEmpty() ? null : values.get(0);
    }

    public List<T> getValues() {
        return values;
    }

    public void addValue(T value) {
        values.add(value);
    }

    public void addValues(List<T> list) {
        values.addAll(list);
    }

    public void setValues(List<T> list) {
        values = new ArrayList<>(list);
    }

    public Node<T> getLeft() {
        return left;
    }

    public void setLeft(Node<T> left) {
        this.left = left;
    }

    public Node<T> getRight() {
        return right;
    }

    public void setRight(Node<T> right) {
        this.right = right;
    }

    public int getHeight() {
        return height;
    }

    public void updateHeight() {
        int leftH = (left == null ? 0 : left.height);
        int rightH = (right == null ? 0 : right.height);
        height = 1 + Math.max(leftH, rightH);
    }
}