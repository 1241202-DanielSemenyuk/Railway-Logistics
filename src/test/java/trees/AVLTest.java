package trees;

import spatialQuerying.trees.AVL;
import spatialQuerying.trees.Node;
import org.junit.jupiter.api.*;
import java.util.*;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class AVLTest {

    static class TestItem {
        int key;
        String value;

        TestItem(int key, String value) {
            this.key = key;
            this.value = value;
        }

        @Override public String toString() { return value; }
    }

    private AVL<TestItem> avl;

    // Comparator for searching an int against a TestItem
    private static final Comparator<Object> SEARCH_CMP = (key, nodeValue) -> {
        int k = (Integer) key;
        TestItem item = (TestItem) nodeValue;
        return Integer.compare(k, item.key);
    };

    @BeforeEach
    void setUp() {
        avl = new AVL<>(Comparator.comparingInt(item -> item.key));
    }

    @Test
    void testEmptyTree() {
        assertTrue(avl.isEmpty());
        assertEquals(0, avl.size());
        assertNull(avl.smallestElement());
        assertEquals(-1, avl.height());
    }

    @Test
    void testSingleInsert() {
        avl.insert(new TestItem(10, "A"));
        assertFalse(avl.isEmpty());
        assertEquals(1, avl.size());
        assertEquals("A", avl.smallestElement().value);
        assertEquals(0, avl.height());
    }

    @Test
    void testMultipleValuesSameKey() {
        avl.insert(new TestItem(5, "A"));
        avl.insert(new TestItem(5, "B"));
        avl.insert(new TestItem(5, "C"));
        assertEquals(1, avl.size());

        Node<TestItem> node = avl.find(5, SEARCH_CMP);

        assertNotNull(node);
        List<String> values = node.getValues().stream()
                .map(i -> i.value)
                .collect(Collectors.toList());
        assertEquals(Arrays.asList("A", "B", "C"), values);
    }

    @Test
    void testMultipleInsertsBalance() {
        avl.insert(new TestItem(10, "A"));
        avl.insert(new TestItem(20, "B"));
        avl.insert(new TestItem(30, "C"));
        avl.insert(new TestItem(25, "D"));
        avl.insert(new TestItem(5, "E"));
        avl.insert(new TestItem(1, "F"));

        assertEquals(6, avl.size());

        List<String> inOrder = new ArrayList<>();
        avl.inOrder().forEach(item -> inOrder.add(item.value));
        assertEquals(Arrays.asList("F", "E", "A", "B", "D", "C"), inOrder);

        assertTrue(avl.height() <= 3);
    }

    @Test
    void testRemoveLeafNode() {
        avl.insert(new TestItem(10, "A"));
        avl.insert(new TestItem(5, "B"));
        avl.insert(new TestItem(15, "C"));

        // Remove using no-dummy approach
        avl.remove(5, SEARCH_CMP);

        assertNull(avl.find(5, SEARCH_CMP));
        assertEquals(2, avl.size());
    }

    @Test
    void testRemoveNodeWithOneChild() {
        avl.insert(new TestItem(10, "A"));
        avl.insert(new TestItem(5, "B"));
        avl.insert(new TestItem(3, "C"));

        avl.remove(5, SEARCH_CMP);

        assertNull(avl.find(5, SEARCH_CMP));
        assertNotNull(avl.find(3, SEARCH_CMP));
        assertEquals(2, avl.size());
    }

    @Test
    void testRemoveNodeWithTwoChildren() {
        avl.insert(new TestItem(10, "A"));
        avl.insert(new TestItem(5, "B"));
        avl.insert(new TestItem(15, "C"));
        avl.insert(new TestItem(12, "D"));
        avl.insert(new TestItem(18, "E"));

        avl.remove(15, SEARCH_CMP);

        assertNull(avl.find(15, SEARCH_CMP));
        assertNotNull(avl.find(12, SEARCH_CMP));
        assertNotNull(avl.find(18, SEARCH_CMP));
        assertEquals(4, avl.size());
        assertTrue(avl.height() <= 3);
    }

    @Test
    void testRemoveNonExistentKey() {
        avl.insert(new TestItem(10, "A"));
        avl.remove(99, SEARCH_CMP);
        assertEquals(1, avl.size());
        assertNotNull(avl.find(10, SEARCH_CMP));
    }

    @Test
    void testEdgeCaseAllDuplicates() {
        for (int i = 0; i < 10; i++) avl.insert(new TestItem(1, "X" + i));

        Node<TestItem> node = avl.find(1, SEARCH_CMP);
        assertNotNull(node);
        assertEquals(10, node.getValues().size());
        assertEquals(1, avl.size());
    }

    @Test
    void testBalanceAfterMultipleInsertionsAndRemovals() {
        int[] keys = {50, 30, 70, 10, 40, 60, 90, 5, 20, 35, 45};
        for (int key : keys) avl.insert(new TestItem(key, "V" + key));

        // Remove a few nodes
        avl.remove(30, SEARCH_CMP);
        avl.remove(70, SEARCH_CMP);

        // Verify height is balanced (AVL property)
        assertTrue(avl.height() <= Math.floor(Math.log(avl.size()) / Math.log(2)) + 1);

        // In-order should be sorted by key
        List<Integer> inOrderKeys = new ArrayList<>();
        avl.inOrder().forEach(v -> inOrderKeys.add(v.key));
        List<Integer> sortedKeys = new ArrayList<>(inOrderKeys);
        Collections.sort(sortedKeys);
        assertEquals(sortedKeys, inOrderKeys);
    }
}