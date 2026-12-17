package spatialQuerying.trees.KDTree;

import java.util.*;
import java.util.function.Function;

/**
 * Builds a balanced KD-Tree using a bulk-loading method.
 *
 * @param <E> the type of elements stored in the tree
 */
public class KDTreeBuilder<E> {

    /** Function to extract the X coordinate from an element */
    private Function<E, Double> xGetter;

    /** Function to extract the Y coordinate from an element */
    private Function<E, Double> yGetter;

    /**
     * Builds a KDTree from pre-sorted lists of elements.
     *
     * @param sortedByX list of elements sorted by their X coordinate
     * @param sortedByY list of elements sorted by their Y coordinate
     * @param xcExtractor function to extract X coordinate from an element
     * @param ycExtractor function to extract Y coordinate from an element
     * @return the constructed KDTree, or an empty tree if validation fails
     */
    public KDTree<E> build(List<E> sortedByX, List<E> sortedByY, Function<E, Double> xcExtractor,
                           Function<E, Double> ycExtractor) {

        KDTree<E> tree = new KDTree<>();

        if (validateData(sortedByX, sortedByY, xcExtractor, ycExtractor)) {
            return tree;
        }

        this.xGetter = xcExtractor;
        this.yGetter = ycExtractor;

        List<E> xList = new ArrayList<>(sortedByX);
        List<E> yList = new ArrayList<>(sortedByY);

        KDNode<E> root = buildRecursive(tree, xList, yList, 0);
        tree.setRoot(root);
        return tree;
    }

    /**
     * Recursively builds the KDTree.
     *
     * @param tree the KDTree being built
     * @param xList current list of elements sorted by X
     * @param yList current list of elements sorted by Y
     * @param depth current depth of recursion (determines split axis)
     * @return the root node of the constructed subtree
     */
    private KDNode<E> buildRecursive(KDTree<E> tree, List<E> xList, List<E> yList, int depth) {

        if (xList.isEmpty()) {
            return null;
        }

        boolean splitByX = (depth % 2) == 0;
        List<E> sortedList = splitByX ? xList : yList;

        Set<E> elementsToRemove = new HashSet<>();
        E median = findMedianBucket(sortedList, elementsToRemove);

        double x = this.xGetter.apply(median);
        double y = this.yGetter.apply(median);

        Point2D point = new Point2D(x, y);

        KDNode<E> node = tree.createNewNode(point, new LinkedList<>(elementsToRemove));

        List<E> newLeftX = new ArrayList<>();
        List<E> newRightX = new ArrayList<>();
        List<E> newLeftY = new ArrayList<>();
        List<E> newRightY = new ArrayList<>();

        double splitValue = splitByX ? x : y;

        // Partition lists into left and right sublists
        partitionLists(xList, elementsToRemove, newLeftX, newRightX, splitByX, splitValue);
        partitionLists(yList, elementsToRemove, newLeftY, newRightY, splitByX, splitValue);

        // Recurse
        depth++;
        KDNode<E> leftChild = buildRecursive(tree, newLeftX, newLeftY, depth);
        KDNode<E> rightChild = buildRecursive(tree, newRightX, newRightY, depth);

        // Link children
        tree.linkLeftChild(node, leftChild);
        tree.linkRightChild(node, rightChild);

        node.updateHeight();

        return node;
    }

    /**
     * Finds the median bucket in a list and collects all elements with the same coordinates.
     *
     * @param values list of elements to search
     * @param bucket set to collect elements belonging to the median bucket
     * @return the median element
     */
    public E findMedianBucket(List<E> values, Set<E> bucket) {

        E median = values.get(values.size() / 2);

        Point2D medianPoint = new Point2D( this.xGetter.apply(median), this.yGetter.apply(median));

        for (E value : values) {

            Point2D valuePoint = new Point2D( this.xGetter.apply(value), this.yGetter.apply(value) );

            if (valuePoint.equals(medianPoint)) {
                bucket.add(value);
            }
        }
        return median;
    }

    /**
     * Partitions a list of elements into left and right sublists based on the split axis and value,
     * excluding elements in the median bucket.
     *
     * @param listToProcess the list to partition
     * @param excludedSet elements to exclude from partitioning
     * @param left list to store left child elements
     * @param right list to store right child elements
     * @param useX true to split along X-axis, false to split along Y-axis
     * @param splitValue the coordinate value used as splitting threshold
     */
    public void partitionLists(List<E> listToProcess, Set<E> excludedSet, List<E> left,
                                List<E> right, boolean useX, double splitValue) {

        Function<E, Double> currentGetter = useX ? this.xGetter : this.yGetter;
        Comparator<Double> cmp = (o1, o2) -> Double.compare(o1, splitValue);

        for (E element : listToProcess) {
            if (excludedSet.contains(element)) continue;

            double coordinate = currentGetter.apply(element);
            int result = cmp.compare(coordinate, splitValue);

            if (result < 0) {
                left.add(element);
            } else {
                right.add(element);
            }
        }
    }

    /**
     * Validates input data before building the KDTree.
     *
     * @param sortedByX list of elements sorted by X
     * @param sortedByY list of elements sorted by Y
     * @param xcExtractor X coordinate extractor
     * @param ycExtractor Y coordinate extractor
     * @return true if data is invalid, false otherwise
     */
    private boolean validateData(List<E> sortedByX, List<E> sortedByY, Function<E, Double> xcExtractor,
                                 Function<E, Double> ycExtractor) {
        return sortedByX == null || sortedByX.isEmpty() || sortedByY == null
                || sortedByX.size() != sortedByY.size() || xcExtractor == null
                || ycExtractor == null;
    }
}
