package spatialQuerying.trees;

import java.util.*;

/**
 * Binary Search Tree (BST) storing a list of values per node.
 * Supports O(1) size retrieval by maintaining a node count.
 * Refactored to remove explicit Key storage.
 *
 * @param <T> type of the value
 */
public class BST<T> implements BSTInterface<T> {

    /** Root node of the BST. */
    protected Node<T> root;

    /** Comparator used to order elements. */
    protected final Comparator<T> comparator;

    /** Total number of nodes in the tree. Updated on insert/remove. */
    protected int nodeCount;

    /**
     * Constructs a BST with a given comparator.
     *
     * @param comparator comparator to order elements
     */
    public BST(Comparator<T> comparator) {
        this.root = null;
        this.comparator = comparator;
        this.nodeCount = 0;
    }

    @Override
    public boolean isEmpty() {
        return root == null;
    }

    /**
     * Finds a node by element (requires an instance of T).
     */
    public Node<T> find(T element) {
        return find(root, element);
    }

    protected Node<T> find(Node<T> node, T element) {
        if (node == null) return null;
        int cmp = comparator.compare(element, node.getElement());

        if (cmp == 0) return node;
        else if (cmp < 0) return find(node.getLeft(), element);
        else return find(node.getRight(), element);
    }

    /**
     * Finds a node using a custom key and comparator.
     * This allows searching without creating dummy objects of type T.
     *
     * @param searchKey The value to search for (e.g., a Double for latitude)
     * @param searchCmp Comparator handling Object vs T comparisons
     * @param <S> Type of the search key
     * @return The node containing matches, or null
     */
    public <S> Node<T> find(S searchKey, Comparator<Object> searchCmp) {
        return findByCustom(root, searchKey, searchCmp);
    }

    private <S> Node<T> findByCustom(Node<T> node, S searchKey, Comparator<Object> searchCmp) {
        if (node == null) return null;

        // Compare the searchKey vs the Node's representative element
        int cmp = searchCmp.compare(searchKey, node.getElement());

        if (cmp == 0) return node;
        else if (cmp < 0) return findByCustom(node.getLeft(), searchKey, searchCmp);
        else return findByCustom(node.getRight(), searchKey, searchCmp);
    }

    @Override
    public void insert(T value) {
        root = insert(root, value);
    }

    private Node<T> insert(Node<T> node, T value) {
        if (node == null) {
            nodeCount++;
            return new Node<>(value);
        }

        int cmp = comparator.compare(value, node.getElement());

        if (cmp == 0) node.addValue(value);
        else if (cmp < 0) node.setLeft(insert(node.getLeft(), value));
        else node.setRight(insert(node.getRight(), value));

        node.updateHeight();
        return node;
    }

    @Override
    public void remove(T element) {
        root = remove(root, element);
    }

    private Node<T> remove(Node<T> node, T element) {
        if (node == null) return null;

        int cmp = comparator.compare(element, node.getElement());

        if (cmp < 0) {
            node.setLeft(remove(node.getLeft(), element));
        } else if (cmp > 0) {
            node.setRight(remove(node.getRight(), element));
        } else {
            // Found the node to remove
            if (node.getLeft() == null) {
                nodeCount--;
                return node.getRight();
            }
            if (node.getRight() == null) {
                nodeCount--;
                return node.getLeft();
            }

            Node<T> successor = node.getRight();
            while (successor.getLeft() != null) successor = successor.getLeft();

            // Replace current node data with successor data
            // Since we don't have a Key, we replace the whole values list
            node.setValues(new ArrayList<>(successor.getValues()));

            // Remove the successor
            // We must remove based on the successor's representative element
            node.setRight(remove(node.getRight(), successor.getElement()));
        }

        node.updateHeight();
        return node;
    }

    /**
     * Removes a node using a custom search criteria (no dummy T required).
     */
    public <S> void remove(S searchKey, Comparator<Object> searchCmp) {
        root = removeByCustom(root, searchKey, searchCmp);
    }

    private <S> Node<T> removeByCustom(Node<T> node, S searchKey, Comparator<Object> searchCmp) {
        if (node == null) return null;

        int cmp = searchCmp.compare(searchKey, node.getElement());

        if (cmp < 0) {
            node.setLeft(removeByCustom(node.getLeft(), searchKey, searchCmp));
        } else if (cmp > 0) {
            node.setRight(removeByCustom(node.getRight(), searchKey, searchCmp));
        } else {
            if (node.getLeft() == null) {
                nodeCount--;
                return node.getRight();
            }
            if (node.getRight() == null) {
                nodeCount--;
                return node.getLeft();
            }

            Node<T> successor = node.getRight();
            while (successor.getLeft() != null) successor = successor.getLeft();

            node.setValues(new ArrayList<>(successor.getValues()));

            // Recursive remove needs to use the standard remove logic for the successor
            // (or we'd need to extract the key from successor, but we have the object T, so we reuse strict remove)
            // To keep it clean, we use the standard remove for the successor since we have the real object now.
            node.setRight(remove(node.getRight(), successor.getElement()));
        }
        node.updateHeight();
        return node;
    }

    @Override
    public int size() {
        return nodeCount;
    }

    @Override
    public int height() {
        return root == null ? -1 : root.getHeight();
    }

    @Override
    public T smallestElement() {
        if (root == null) return null;
        Node<T> curr = root;
        while (curr.getLeft() != null) curr = curr.getLeft();
        return curr.getElement();
    }

    // --- Traversals ---

    @Override
    public Iterable<T> inOrder() {
        List<T> out = new ArrayList<>();
        inOrder(root, out);
        return out;
    }

    private void inOrder(Node<T> node, List<T> out) {
        if (node == null) return;
        inOrder(node.getLeft(), out);
        out.addAll(node.getValues());
        inOrder(node.getRight(), out);
    }

    @Override
    public Iterable<T> preOrder() {
        List<T> out = new ArrayList<>();
        preOrder(root, out);
        return out;
    }

    private void preOrder(Node<T> node, List<T> out) {
        if (node == null) return;
        out.addAll(node.getValues());
        preOrder(node.getLeft(), out);
        preOrder(node.getRight(), out);
    }

    @Override
    public Iterable<T> postOrder() {
        List<T> out = new ArrayList<>();
        postOrder(root, out);
        return out;
    }

    private void postOrder(Node<T> node, List<T> out) {
        if (node == null) return;
        postOrder(node.getLeft(), out);
        postOrder(node.getRight(), out);
        out.addAll(node.getValues());
    }

    @Override
    public Map<Integer, List<T>> nodesByLevel() {
        Map<Integer, List<T>> map = new HashMap<>();
        nodesByLevel(root, 0, map);
        return map;
    }

    private void nodesByLevel(Node<T> node, int level, Map<Integer, List<T>> map) {
        if (node == null) return;
        map.putIfAbsent(level, new ArrayList<>());
        map.get(level).addAll(node.getValues());
        nodesByLevel(node.getLeft(), level + 1, map);
        nodesByLevel(node.getRight(), level + 1, map);
    }
}