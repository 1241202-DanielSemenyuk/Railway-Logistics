package spatialQuerying.trees;

import java.util.ArrayList;
import java.util.Comparator;

/**
 * Implementation of an AVL (Adelson-Velsky and Landis) self-balancing Binary Search Tree.
 * Stores a list of values in each node.
 *
 * @param <T> type of values stored in each node
 */
public class AVL<T> extends BST<T> {

    public AVL(Comparator<T> comparator) {
        super(comparator);
    }

    private int balanceFactor(Node<T> node) {
        int leftH = node.getLeft() == null ? 0 : node.getLeft().getHeight();
        int rightH = node.getRight() == null ? 0 : node.getRight().getHeight();
        return rightH - leftH;
    }

    private Node<T> rightRotation(Node<T> node) {
        Node<T> leftSon = node.getLeft();
        node.setLeft(leftSon.getRight());
        leftSon.setRight(node);

        node.updateHeight();
        leftSon.updateHeight();

        return leftSon;
    }

    private Node<T> leftRotation(Node<T> node) {
        Node<T> rightSon = node.getRight();
        node.setRight(rightSon.getLeft());
        rightSon.setLeft(node);

        node.updateHeight();
        rightSon.updateHeight();

        return rightSon;
    }

    private Node<T> twoRotations(Node<T> node) {
        if (balanceFactor(node) < 0) {
            node.setLeft(leftRotation(node.getLeft()));
            return rightRotation(node);
        } else {
            node.setRight(rightRotation(node.getRight()));
            return leftRotation(node);
        }
    }

    private Node<T> balanceNode(Node<T> node) {
        int balance = balanceFactor(node);

        if (balance < -1) {
            if (balanceFactor(node.getLeft()) > 0) node = twoRotations(node);
            else node = rightRotation(node);
        } else if (balance > 1) {
            if (balanceFactor(node.getRight()) < 0) node = twoRotations(node);
            else node = leftRotation(node);
        }

        return node;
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
        else if (cmp < 0) {
            node.setLeft(insert(node.getLeft(), value));
            node = balanceNode(node);
        } else {
            node.setRight(insert(node.getRight(), value));
            node = balanceNode(node);
        }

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
            node = balanceNode(node);
        } else if (cmp > 0) {
            node.setRight(remove(node.getRight(), element));
            node = balanceNode(node);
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
            // We must use the specific remove logic for the successor
            // Here we can call the standard remove because we have the successor element
            node.setRight(remove(node.getRight(), successor.getElement()));
            node = balanceNode(node);
        }

        node.updateHeight();
        return node;
    }
}