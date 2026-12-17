package trees;

import spatialQuerying.trees.BST;
import spatialQuerying.trees.Node;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class BSTTest {

    // Helper class representing a complex object
    static class TestItem {
        int key;
        String value;

        TestItem(int key, String value) {
            this.key = key;
            this.value = value;
        }

        @Override public String toString() { return value; }
    }

    private BST<TestItem> bst;

    // Comparator for "No Dummy" operations: Compares an Integer (search key) vs TestItem
    private static final Comparator<Object> SEARCH_CMP = (key, nodeValue) -> {
        int k = (Integer) key;
        TestItem item = (TestItem) nodeValue;
        return Integer.compare(k, item.key);
    };

    @BeforeEach
    void setUp() {
        // Standard comparator for insertions (TestItem vs TestItem)
        bst = new BST<>(Comparator.comparingInt(item -> item.key));
    }

    @Test
    void testEmptyTree() {
        assertTrue(bst.isEmpty());
        assertEquals(0, bst.size());
        assertNull(bst.smallestElement());
        assertEquals(-1, bst.height());
        assertFalse(bst.inOrder().iterator().hasNext());
    }

    @Test
    void testInsertSingleNode() {
        bst.insert(new TestItem(10, "A"));
        assertFalse(bst.isEmpty());
        assertEquals(1, bst.size());
        assertEquals("A", bst.smallestElement().value);
        assertEquals(0, bst.height());

        // Test FIND using generic Object key (No Dummy creation)
        Node<TestItem> node = bst.find(10, SEARCH_CMP);
        assertNotNull(node);
        assertEquals(1, node.getValues().size());
        assertEquals("A", node.getValues().get(0).value);
    }

    @Test
    void testInsertMultipleValuesSameKey() {
        bst.insert(new TestItem(5, "A"));
        bst.insert(new TestItem(5, "B"));
        bst.insert(new TestItem(5, "C"));

        // Find using integer key
        Node<TestItem> node = bst.find(5, SEARCH_CMP);
        assertNotNull(node);
        assertEquals(3, node.getValues().size());

        List<String> values = node.getValues().stream().map(i -> i.value).collect(Collectors.toList());
        assertEquals(Arrays.asList("A", "B", "C"), values);
        assertEquals(1, bst.size()); // still only 1 node structure-wise
    }

    @Test
    void testInsertMultipleNodes() {
        bst.insert(new TestItem(10, "A"));
        bst.insert(new TestItem(5, "B"));
        bst.insert(new TestItem(15, "C"));
        bst.insert(new TestItem(3, "D"));
        bst.insert(new TestItem(7, "E"));

        assertEquals(5, bst.size());
        assertEquals(2, bst.height());
        assertEquals("D", bst.smallestElement().value);

        List<String> inOrder = new ArrayList<>();
        bst.inOrder().forEach(i -> inOrder.add(i.value));
        assertEquals(Arrays.asList("D", "B", "E", "A", "C"), inOrder);
    }

    @Test
    void testRemoveLeafNode() {
        bst.insert(new TestItem(10, "A"));
        bst.insert(new TestItem(5, "B"));
        bst.insert(new TestItem(15, "C"));

        // Remove using integer key (No Dummy)
        bst.remove(5, SEARCH_CMP);

        assertNull(bst.find(5, SEARCH_CMP));
        assertEquals(2, bst.size());
    }

    @Test
    void testRemoveNodeWithOneChild() {
        bst.insert(new TestItem(10, "A"));
        bst.insert(new TestItem(5, "B"));
        bst.insert(new TestItem(3, "C"));

        bst.remove(5, SEARCH_CMP);

        assertNull(bst.find(5, SEARCH_CMP));
        assertEquals(2, bst.size());
        assertNotNull(bst.find(3, SEARCH_CMP));
    }

    @Test
    void testRemoveNodeWithTwoChildren() {
        bst.insert(new TestItem(10, "A"));
        bst.insert(new TestItem(5, "B"));
        bst.insert(new TestItem(15, "C"));
        bst.insert(new TestItem(12, "D"));
        bst.insert(new TestItem(18, "E"));

        bst.remove(15, SEARCH_CMP);

        assertNull(bst.find(15, SEARCH_CMP));
        assertEquals(4, bst.size());
        assertNotNull(bst.find(12, SEARCH_CMP));
        assertNotNull(bst.find(18, SEARCH_CMP));
    }

    @Test
    void testRemoveNonExistingKey() {
        bst.insert(new TestItem(10, "A"));
        bst.remove(99, SEARCH_CMP); // non-existing
        assertEquals(1, bst.size());
        assertNotNull(bst.find(10, SEARCH_CMP));
    }

    @Test
    void testRemoveUsingDummyObject() {
        // Validates that the classic remove(T element) still works
        bst.insert(new TestItem(10, "A"));
        bst.insert(new TestItem(20, "B"));

        bst.remove(new TestItem(10, null)); // Dummy object with key 10

        assertEquals(1, bst.size());
        assertNull(bst.find(10, SEARCH_CMP));
        assertEquals("B", bst.smallestElement().value);
    }

    @Test
    void testNodesByLevel() {
        bst.insert(new TestItem(10, "A"));
        bst.insert(new TestItem(5, "B"));
        bst.insert(new TestItem(15, "C"));
        bst.insert(new TestItem(3, "D"));
        bst.insert(new TestItem(7, "E"));

        Map<Integer, List<TestItem>> map = bst.nodesByLevel();
        assertEquals(3, map.size());

        List<String> level0 = map.get(0).stream().map(i -> i.value).collect(Collectors.toList());
        List<String> level1 = map.get(1).stream().map(i -> i.value).collect(Collectors.toList());
        List<String> level2 = map.get(2).stream().map(i -> i.value).collect(Collectors.toList());

        assertEquals(Arrays.asList("A"), level0);
        assertEquals(Arrays.asList("B", "C"), level1);
        assertEquals(Arrays.asList("D", "E"), level2);
    }

    @Test
    void testTraversals() {
        bst.insert(new TestItem(10, "A"));
        bst.insert(new TestItem(5, "B"));
        bst.insert(new TestItem(15, "C"));
        bst.insert(new TestItem(3, "D"));
        bst.insert(new TestItem(7, "E"));

        List<String> inOrder = new ArrayList<>();
        bst.inOrder().forEach(i -> inOrder.add(i.value));
        assertEquals(Arrays.asList("D", "B", "E", "A", "C"), inOrder);

        List<String> preOrder = new ArrayList<>();
        bst.preOrder().forEach(i -> preOrder.add(i.value));
        assertEquals(Arrays.asList("A", "B", "D", "E", "C"), preOrder);

        List<String> postOrder = new ArrayList<>();
        bst.postOrder().forEach(i -> postOrder.add(i.value));
        assertEquals(Arrays.asList("D", "E", "B", "C", "A"), postOrder);
    }

    @Test
    void testEdgeCaseAllDuplicateKeys() {
        for (int i = 0; i < 10; i++) bst.insert(new TestItem(1, "X" + i));
        Node<TestItem> node = bst.find(1, SEARCH_CMP);
        assertNotNull(node);
        assertEquals(10, node.getValues().size());
        assertEquals(1, bst.size());
    }
}