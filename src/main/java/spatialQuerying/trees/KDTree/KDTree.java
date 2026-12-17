package spatialQuerying.trees.KDTree;

import spatialQuerying.SpatialStation;

import java.util.*;

import static Utilities.HaversineDistance.calculateHaversineDistance;
import static Utilities.HaversineDistance.convertDeltaToKm;

/**
 * Represents a KD-Tree data structure.
 *
 * @param <E> the type of elements stored in the tree
 */
public class KDTree<E> {

    /** Root node of the tree */
    private KDNode<E> root;

    /** Total number of nodes in the tree */
    private int size;

    /** Set of distinct bucket sizes (number of elements in nodes) */
    private Set<Integer> distinctBucketSizes;

    /**
     * Constructs an empty KDTree.
     */
    public KDTree() {
        this.root = null;
        size = 0;
        this.distinctBucketSizes = new HashSet<>();
    }

    /**
     * Sets the root of the tree.
     *
     * @param root the node to set as root
     */
    void setRoot(KDNode<E> root) {
        this.root = root;
        if (root != null) {
            addBucketSize(root);
        }
        this.size++;
    }

    /**
     * Creates a new KDNode with the given coordinates and elements.
     *
     * @param x the x-coordinate
     * @param y the y-coordinate
     * @param element the elements to store in the node
     * @return the newly created KDNode
     */
    KDNode<E> createNewNode(double x, double y, List<E> element) {
        return createNewNode(new Point2D(x,y), element);
    }

    KDNode<E> createNewNode(Point2D point2D, List<E> element) {
        return new KDNode<>(point2D, element);
    }

    /**
     * Links a node as the left child of a parent node.
     *
     * @param parent the parent node
     * @param child the child node to link
     */
    void linkLeftChild(KDNode<E> parent, KDNode<E> child) {
        if (parent != null) {
            if (parent.left == null && child != null) {
                this.size++;
                addBucketSize(child);
            }
            parent.left = child;
        }
    }

    /**
     * Links a node as the right child of a parent node.
     *
     * @param parent the parent node
     * @param child the child node to link
     */
    void linkRightChild(KDNode<E> parent, KDNode<E> child) {
        if (parent != null) {
            if (parent.right == null && child != null) {
                this.size++;
                addBucketSize(child);
            }
            parent.right = child;
        }
    }

    /**
     * Returns the root of the tree.
     *
     * @return the root node
     */
    public KDNode<E> getRoot() {
        return root;
    }

    /**
     * Returns the total number of nodes in the tree.
     *
     * @return the size of the tree
     */
    public int getSize() {
        return size;
    }

    /**
     * Returns the height of the tree.
     *
     * @return the height of the root node
     */
    public int getHeight() {
        return root.height;
    }

    /**
     * Returns a set of distinct bucket sizes in the tree.
     *
     * @return a set containing the sizes of element lists in all nodes
     */
    public Set<Integer> getDistinctBucketSizes() {
        return new HashSet<>(distinctBucketSizes);
    }

    private void addBucketSize(KDNode<E> node) {

        int size = node.getAllElements().size();

        distinctBucketSizes.add(size);
    }


    public static <E> int computeHeight(KDNode<E> node) {
        if (node == null) {
            return -1; // null node: height -1
        }
        int leftHeight = computeHeight(node.getLeft());
        int rightHeight = computeHeight(node.getRight());
        return 1 + Math.max(leftHeight, rightHeight);
    }

    public static <E> int computeHeightNodes(KDNode<E> node) {
        if (node == null) return 0; // null node: 0
        int leftHeight = computeHeightNodes(node.getLeft());
        int rightHeight = computeHeightNodes(node.getRight());
        return 1 + Math.max(leftHeight, rightHeight);
    }

    /**
     * Recursive helper to find nearest N neighbors in the KD-tree.
     *
     * @param maxNumber number of neighbors to find
     * @param latitude query latitude
     * @param longitude query longitude
     * @param timeZoneFilter time zone filtering criterion
     * @param bestN priority queue storing best candidates
     * @param xOrY true for longitude comparison, false for latitude
     * @param node current KD-tree node
     */

    public static void findNearestNNeighbours(int maxNumber, double latitude, double longitude, String timeZoneFilter, PriorityQueue<SpatialStation> bestN, boolean xOrY, KDNode<SpatialStation> node){

        if (node == null) return;

        SpatialStation st = node.getAllElements().getFirst(); //nodes can have multiple stations but we only need one to know its lat and lon

        double d = calculateHaversineDistance(st.getLatitude(), st.getLongitude(), latitude, longitude);

        boolean filtering = "None".equals(timeZoneFilter) || timeZoneFilter.equals(st.getLocation().getTimeZoneGroup());

        if(filtering) {
            if(bestN.size() < maxNumber){
                bestN.add(st);
            } else{
                SpatialStation farthest = bestN.peek();
                double farthestDistance = calculateHaversineDistance(farthest.getLatitude(), farthest.getLongitude(), latitude, longitude);

                if(d < farthestDistance){
                    bestN.poll();
                    bestN.add(st);
                }
            }
        }

        double delta = xOrY ? longitude - st.getLongitude() : latitude - st.getLatitude();
        double deltaKm = convertDeltaToKm(delta, xOrY, st.getLatitude());

        KDNode<SpatialStation> first = delta < 0 ? node.getLeft() : node.getRight();
        KDNode<SpatialStation> second = delta < 0 ? node.getRight() : node.getLeft();

        findNearestNNeighbours(maxNumber,latitude,longitude,timeZoneFilter,bestN, !xOrY, first);

        double worst;

        if(bestN.size() < maxNumber){
            worst = Double.MAX_VALUE;
        }else{
            SpatialStation currentFarthest = bestN.peek();
            double farthestLat = currentFarthest.getLatitude();
            double farthestLon = currentFarthest.getLongitude();

            worst = calculateHaversineDistance(farthestLat,farthestLon,latitude,longitude);
        }

        if (deltaKm < worst){
            findNearestNNeighbours(maxNumber,latitude,longitude,timeZoneFilter,bestN, !xOrY, second);
        }
    }
    
    public void rangeSearch(double latMin, double latMax, double lonMin, double lonMax, boolean xOrY, List<E> result) {
        rangeSearch(latMin, latMax, lonMin, lonMax, root, xOrY, result);
    }

    /**
     * Recursively searches the KD-tree for stations inside the specified rectangle
     * and adds them to the result list. Uses pruning to avoid unnecessary branches.
     *
     * @param latMin minimum latitude of the search rectangle
     * @param latMax maximum latitude of the search rectangle
     * @param lonMin minimum longitude of the search rectangle
     * @param lonMax maximum longitude of the search rectangle
     * @param node the current KDNode being inspected
     * @param xOrY if true, splits are along latitude (X); if false, along longitude (Y)
     * @param result list to collect stations found within the rectangle
     */
    public void rangeSearch(double latMin, double latMax, double lonMin, double lonMax,
                             KDNode<E> node, boolean xOrY, List<E> result) {

        if (node == null) return;

        // X = latitude, Y = longitude
        double lat = node.getX();
        double lon = node.getY();

        if (lat >= latMin && lat <= latMax && lon >= lonMin && lon <= lonMax) {
            result.addAll(node.getAllElements());
        }

        // Prune
        if (xOrY) { // latitude (X)
            if (latMin <= lat) {
                rangeSearch(latMin, latMax, lonMin, lonMax, node.getLeft(), !xOrY, result);
            }
            if (lat <= latMax) {
                rangeSearch(latMin, latMax, lonMin, lonMax, node.getRight(), !xOrY, result);
            }
        } else { // longitude (Y)
            if (lonMin <= lon) {
                rangeSearch(latMin, latMax, lonMin, lonMax, node.getLeft(), !xOrY, result);
            }
            if (lon <= lonMax) {
                rangeSearch(latMin, latMax, lonMin, lonMax, node.getRight(), !xOrY, result);
            }
        }
    }
}
