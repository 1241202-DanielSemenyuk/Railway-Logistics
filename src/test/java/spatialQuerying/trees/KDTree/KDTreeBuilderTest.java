package spatialQuerying.trees.KDTree;

import spatialQuerying.trees.KDTree.KDNode;
import spatialQuerying.trees.KDTree.KDTree;
import spatialQuerying.trees.KDTree.KDTreeBuilder;
import org.junit.jupiter.api.*;

import java.awt.*;
import java.util.*;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class KDTreeBuilderTest {

    private KDTreeBuilder<Point> builder;

    private List<Point> sortedByX;
    private List<Point> sortedByY;

    @BeforeEach
    void setup() {
        builder = new KDTreeBuilder<>();

        sortedByX = List.of(
                new Point(1, 5),
                new Point(2, 4),
                new Point(3, 3),
                new Point(4, 2),
                new Point(5, 1)
        );

        sortedByY = List.of(
                new Point(5, 1),
                new Point(4, 2),
                new Point(3, 3),
                new Point(2, 4),
                new Point(1, 5)
        );
    }

    // -------------------------------------------------------------
    //  ValidateData Tests
    // -------------------------------------------------------------

    @Test
    void testValidateData_nullLists() {
        KDTree<Point> tree = builder.build(null, sortedByY, Point::getX, Point::getY);
        assertEquals(0, tree.getSize());
        assertNull(tree.getRoot());
    }

    @Test
    void testValidateData_differentSizes() {
        List<Point> shorter = List.of(new Point(1, 1));

        KDTree<Point> tree = builder.build(shorter, sortedByY, Point::getX, Point::getY);
        assertEquals(0, tree.getSize());
        assertNull(tree.getRoot());
    }

    @Test
    void testValidateData_nullExtractors() {
        KDTree<Point> tree = builder.build(sortedByX, sortedByY, null, Point::getY);
        assertEquals(0, tree.getSize());
        assertNull(tree.getRoot());
    }

    // -------------------------------------------------------------
    //  findMedianBucket Tests
    // -------------------------------------------------------------

    @Test
    void testFindMedianBucket_singleElement() {
        builder.build(sortedByX, sortedByY, Point::getX, Point::getY); // inicializa getters

        List<Point> list = List.of(new Point(10, 20));
        Set<Point> bucket = new HashSet<>();

        Point median = builder.findMedianBucket(list, bucket);

        assertEquals(list.get(0), median);
        assertEquals(1, bucket.size());
    }

    @Test
    void testFindMedianBucket_duplicateCoordinates() {
        builder.build(sortedByX, sortedByY, Point::getX, Point::getY);

        List<Point> list = List.of(
                new Point(2, 3),
                new Point(2, 3),
                new Point(2, 3)
        );

        Set<Point> bucket = new HashSet<>();
        Point median = builder.findMedianBucket(list, bucket);

        assertEquals(1, bucket.size());
        assertEquals(2, median.getX());
        assertEquals(3, median.getY());
    }


    // -------------------------------------------------------------
    //  Build Tree Tests
    // -------------------------------------------------------------

    @Test
    void testBuild_validInput_createsTree() {
        KDTree<Point> tree = builder.build(sortedByX, sortedByY, Point::getX, Point::getY);

        assertNotNull(tree.getRoot());
        assertEquals(1, tree.getRoot().getAllElements().size());
        assertEquals(5, tree.getSize()); // árvore cheia 5 elementos = 5 nodes
    }

    @Test
    void testBuild_rootIsMedian() {
        KDTree<Point> tree = builder.build(sortedByX, sortedByY, Point::getX, Point::getY);

        KDNode<Point> root = tree.getRoot();
        assertNotNull(root);

        // median by X is element with x=3
        assertEquals(3.0, root.getX());
    }

    @Test
    void testBuild_balancedStructure() {
        KDTree<Point> tree = builder.build(sortedByX, sortedByY, Point::getX, Point::getY);

        KDNode<Point> root = tree.getRoot();

        assertNotNull(root.left);
        assertNotNull(root.right);

        assertTrue(tree.getHeight() >= 1);
    }

    // -------------------------------------------------------------
    //  partitionLists Tests
    // -------------------------------------------------------------

    @Test
    void testPartitionLists_correctSplit() {
        builder.build(sortedByX, sortedByY, Point::getX, Point::getY);

        Set<Point> excluded = new HashSet<>();
        excluded.add(new Point(3, 3));

        List<Point> left = new ArrayList<>();
        List<Point> right = new ArrayList<>();

        builder.partitionLists(sortedByX, excluded, left, right, true, 3.0);

        assertTrue(left.stream().allMatch(p -> p.getX() < 3));
        assertTrue(right.stream().allMatch(p -> p.getX() > 3));
    }

    // -------------------------------------------------------------
    //  Distinct Bucket Sizes
    // -------------------------------------------------------------

    @Test
    void testDistinctBucketSizes() {
        KDTree<Point> tree = builder.build(sortedByX, sortedByY, Point::getX, Point::getY);

        assertTrue(tree.getDistinctBucketSizes().contains(1));
        assertFalse(tree.getDistinctBucketSizes().contains(0));
    }
}
