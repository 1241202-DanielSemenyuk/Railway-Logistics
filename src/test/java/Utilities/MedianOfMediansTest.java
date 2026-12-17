package Utilities;

import org.junit.jupiter.api.Test;

import java.util.Comparator;

import static org.junit.jupiter.api.Assertions.*;

class MedianOfMediansTest {

    private static final Comparator<Integer> INT_CMP = Integer::compareTo;

    @Test
    void testSelectMiddleElement() {
        Integer[] arr = {3, 1, 4, 2, 5};
        int result = MedianOfMedians.select(arr, 2, INT_CMP);
        assertEquals(3, result);
    }

    @Test
    void testSelectSmallestElement() {
        Integer[] arr = {9, 7, 5, 3, 1};
        int result = MedianOfMedians.select(arr, 0, INT_CMP);
        assertEquals(1, result);
    }

    @Test
    void testSelectLargestElement() {
        Integer[] arr = {4, 10, 2, 8, 6};
        int result = MedianOfMedians.select(arr, 4, INT_CMP);
        assertEquals(10, result);
    }

    @Test
    void testSelectIndexReturnsCorrectPosition() {
        Integer[] arr = {8, 3, 5, 2, 7};
        int idx = MedianOfMedians.selectIndex(arr, 0, arr.length - 1, 2, INT_CMP);
        Integer[] sorted = arr.clone();
        java.util.Arrays.sort(sorted);
        assertEquals(sorted[2], arr[idx]);
    }

    @Test
    void testRepeatedValues() {
        Integer[] arr = {5, 5, 5, 5, 5};
        int result = MedianOfMedians.select(arr, 2, INT_CMP);
        assertEquals(5, result);
    }

    @Test
    void testSingleElementArray() {
        Integer[] arr = {42};
        int result = MedianOfMedians.select(arr, 0, INT_CMP);
        assertEquals(42, result);
    }

    @Test
    void testEvenNumberOfElements() {
        Integer[] arr = {7, 1, 3, 5, 9, 11};
        int result = MedianOfMedians.select(arr, 3, INT_CMP);
        assertEquals(7, result);
    }

    @Test
    void testArrayAlreadySorted() {
        Integer[] arr = {1, 2, 3, 4, 5, 6, 7};
        int result = MedianOfMedians.select(arr, 5, INT_CMP);
        assertEquals(6, result);
    }

    @Test
    void testArrayReverseSorted() {
        Integer[] arr = {9, 8, 7, 6, 5, 4};
        int result = MedianOfMedians.select(arr, 2, INT_CMP);
        assertEquals(6, result);
    }

    @Test
    void testNullArrayThrowsException() {
        assertThrows(IllegalArgumentException.class, () ->
                MedianOfMedians.select(null, 0, INT_CMP));
    }

    @Test
    void testEmptyArrayThrowsException() {
        Integer[] arr = {};
        assertThrows(IllegalArgumentException.class, () ->
                MedianOfMedians.select(arr, 0, INT_CMP));
    }

    @Test
    void testKOutOfBoundsThrowsException() {
        Integer[] arr = {1, 2, 3};
        assertThrows(IndexOutOfBoundsException.class, () ->
                MedianOfMedians.select(arr, 3, INT_CMP));
    }

    @Test
    void testSelectIndexKOutOfRangeThrowsException() {
        Integer[] arr = {1, 2, 3};
        assertThrows(IndexOutOfBoundsException.class, () ->
                MedianOfMedians.selectIndex(arr, 0, 2, 5, INT_CMP));
    }

    @Test
    void testNegativeKThrowsException() {
        Integer[] arr = {1, 2, 3};
        assertThrows(IndexOutOfBoundsException.class, () ->
                MedianOfMedians.select(arr, -1, INT_CMP));
    }

}