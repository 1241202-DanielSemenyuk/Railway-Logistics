package spatialQuerying.trees.KDTree;

import spatialQuerying.trees.KDTree.KDNode;
import spatialQuerying.trees.KDTree.KDTree;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class KDTreeTest {

    @Test
    void testEmptyTree() {
        KDTree<Integer> tree = new KDTree<>();

        assertNull(tree.getRoot());
        assertEquals(0, tree.getSize());
        assertTrue(tree.getDistinctBucketSizes().isEmpty());
    }

    @Test
    void testSetRoot() {
        KDTree<String> tree = new KDTree<>();

        KDNode<String> root = tree.createNewNode(5, 10, List.of("A", "B"));

        tree.setRoot(root);

        assertEquals(root, tree.getRoot());
        assertEquals(1, tree.getSize());
        assertEquals(Set.of(2), tree.getDistinctBucketSizes());
        assertEquals(0, tree.getHeight()); // altura começa a 0
    }

    @Test
    void testCreateNewNode() {
        KDTree<Integer> tree = new KDTree<>();

        KDNode<Integer> node = tree.createNewNode(3, 4, List.of(10, 20, 30));

        assertEquals(3, node.getX());
        assertEquals(4, node.getY());
        assertEquals(List.of(10, 20, 30), node.getAllElements());
    }

    @Test
    void testLinkLeftChild() {
        KDTree<Integer> tree = new KDTree<>();

        KDNode<Integer> root = tree.createNewNode(0, 0, List.of(1));
        KDNode<Integer> left = tree.createNewNode(-1, 0, List.of(2, 3));

        tree.setRoot(root);
        assertEquals(1, tree.getSize());
        assertEquals(0, tree.getHeight());

        tree.linkLeftChild(root, left);

        assertEquals(left, root.left);
        assertEquals(2, tree.getSize());
        assertEquals(Set.of(1, 2), tree.getDistinctBucketSizes());
    }

    @Test
    void testLinkRightChild() {
        KDTree<Integer> tree = new KDTree<>();

        KDNode<Integer> root = tree.createNewNode(0, 0, List.of(10));
        KDNode<Integer> right = tree.createNewNode(1, 0, List.of(20, 30, 40));

        tree.setRoot(root);
        assertEquals(1, tree.getSize());

        tree.linkRightChild(root, right);

        assertEquals(right, root.right);
        assertEquals(2, tree.getSize());
        assertEquals(Set.of(1, 3), tree.getDistinctBucketSizes());
    }

    @Test
    void testNodeHeightUpdates() {
        KDTree<Integer> tree = new KDTree<>();

        KDNode<Integer> root = tree.createNewNode(0, 0, List.of(1));
        KDNode<Integer> left = tree.createNewNode(-1, 0, List.of(2));
        KDNode<Integer> right = tree.createNewNode(1, 0, List.of(3));
        KDNode<Integer> leftLeft = tree.createNewNode(-2, 0, List.of(4));

        tree.setRoot(root);
        tree.linkLeftChild(root, left);
        tree.linkRightChild(root, right);
        tree.linkLeftChild(left, leftLeft);

        // update heights
        leftLeft.updateHeight();
        left.updateHeight();
        right.updateHeight();
        root.updateHeight();

        assertEquals(0, leftLeft.height);
        assertEquals(1, left.height);
        assertEquals(0, right.height);
        assertEquals(2, root.height);

        assertEquals(2, tree.getHeight());
    }

    @Test
    void testMultiLevelTree() {
        KDTree<String> tree = new KDTree<>();

        // Cria nodes
        KDNode<String> root = tree.createNewNode(0, 0, List.of("root1", "root2"));
        KDNode<String> left = tree.createNewNode(-1, -1, List.of("left1"));
        KDNode<String> right = tree.createNewNode(1, -1, List.of("right1", "right2", "right3"));
        KDNode<String> leftLeft = tree.createNewNode(-2, -2, List.of("leftLeft1", "leftLeft2"));
        KDNode<String> leftRight = tree.createNewNode(0, -2, List.of("leftRight1"));
        KDNode<String> rightRight = tree.createNewNode(2, -2, List.of("rightRight1", "rightRight2"));

        // Constrói árvore
        tree.setRoot(root);
        tree.linkLeftChild(root, left);
        tree.linkRightChild(root, right);
        tree.linkLeftChild(left, leftLeft);
        tree.linkRightChild(left, leftRight);
        tree.linkRightChild(right, rightRight);

        // Atualiza alturas
        leftLeft.updateHeight();
        leftRight.updateHeight();
        rightRight.updateHeight();
        left.updateHeight();
        right.updateHeight();
        root.updateHeight();

        // Verificações
        assertEquals(6, tree.getSize(), "Size total da árvore deve ser 6");
        assertEquals(2, tree.getHeight(), "Altura da árvore deve ser 2");

        // Distinct buckets
        Set<Integer> expectedBuckets = Set.of(1, 2, 3);
        assertEquals(expectedBuckets, tree.getDistinctBucketSizes(), "Distinct bucket sizes incorretos");

        // Verifica elementos nos nodes
        assertEquals(List.of("root1", "root2"), root.getAllElements());
        assertEquals(List.of("left1"), left.getAllElements());
        assertEquals(List.of("right1", "right2", "right3"), right.getAllElements());
        assertEquals(List.of("leftLeft1", "leftLeft2"), leftLeft.getAllElements());
        assertEquals(List.of("leftRight1"), leftRight.getAllElements());
        assertEquals(List.of("rightRight1", "rightRight2"), rightRight.getAllElements());

        // Verifica alturas de cada node
        assertEquals(0, leftLeft.height);
        assertEquals(0, leftRight.height);
        assertEquals(0, rightRight.height);
        assertEquals(1, left.height);
        assertEquals(1, right.height);
        assertEquals(2, root.height);
    }

    @Test
    void testAddingElementsToNodes() {
        KDTree<Integer> tree = new KDTree<>();

        KDNode<Integer> root = tree.createNewNode(0, 0, List.of(1, 2));
        KDNode<Integer> left = tree.createNewNode(-1, -1, List.of(3));
        KDNode<Integer> right = tree.createNewNode(1, 1, List.of(4, 5));

        tree.setRoot(root);
        tree.linkLeftChild(root, left);
        tree.linkRightChild(root, right);


        left.updateHeight();
        right.updateHeight();
        root.updateHeight();

        assertEquals(List.of(1, 2), root.getAllElements());
        assertEquals(List.of(3), left.getAllElements());
        assertEquals(List.of(4, 5), right.getAllElements());

        assertEquals(3, tree.getSize());
        Set<Integer> expectedBuckets = Set.of(1, 2);
        assertEquals(expectedBuckets, tree.getDistinctBucketSizes());
    }

    @Test
    void testComplexTreeStructureWithMultipleLevels() {
        KDTree<String> tree = new KDTree<>();

        // Nível 0
        KDNode<String> root = tree.createNewNode(0, 0, List.of("r"));

        // Nível 1
        KDNode<String> l1 = tree.createNewNode(-1, -1, List.of("l1"));
        KDNode<String> r1 = tree.createNewNode(1, -1, List.of("r1"));

        // Nível 2
        KDNode<String> l2 = tree.createNewNode(-2, -2, List.of("l2"));
        KDNode<String> r2 = tree.createNewNode(2, -2, List.of("r2"));

        // Nível 3
        KDNode<String> l3 = tree.createNewNode(-3, -3, List.of("l3"));

        tree.setRoot(root);
        tree.linkLeftChild(root, l1);
        tree.linkRightChild(root, r1);
        tree.linkLeftChild(l1, l2);
        tree.linkRightChild(r1, r2);
        tree.linkLeftChild(l2, l3);

        // Atualiza alturas
        l3.updateHeight();
        l2.updateHeight();
        r2.updateHeight();
        l1.updateHeight();
        r1.updateHeight();
        root.updateHeight();

        assertEquals(6, tree.getSize());
        assertEquals(3, tree.getHeight());

        // Elementos corretos
        assertEquals(List.of("r"), root.getAllElements());
        assertEquals(List.of("l1"), l1.getAllElements());
        assertEquals(List.of("r1"), r1.getAllElements());
        assertEquals(List.of("l2"), l2.getAllElements());
        assertEquals(List.of("r2"), r2.getAllElements());
        assertEquals(List.of("l3"), l3.getAllElements());

        // Alturas de cada node
        assertEquals(0, l3.height);
        assertEquals(1, l2.height);
        assertEquals(0, r2.height);
        assertEquals(2, l1.height);
        assertEquals(1, r1.height);
        assertEquals(3, root.height);

        // Distinct bucket sizes
        assertEquals(Set.of(1), tree.getDistinctBucketSizes());
    }
}
