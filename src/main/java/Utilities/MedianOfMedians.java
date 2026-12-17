package Utilities;

import java.util.Comparator;

/**
 * Implements the Median of Medians algorithm to deterministically select
 * the k-th smallest element in an array.
 * <p>
 * Guarantees O(n) worst-case time complexity by carefully choosing a pivot
 * that splits the array well.
 */
public final class MedianOfMedians {

    /**
     * Selects the k-th smallest element in the array.
     *
     * @param arr the array to search
     * @param k   the index (0-based) of the element to find
     * @param cmp comparator to define ordering
     * @param <T> type of elements
     * @return the k-th smallest element
     * @throws IllegalArgumentException  if array is null or empty
     * @throws IndexOutOfBoundsException if k is out of bounds
     */
    public static <T> T select(T[] arr, int k, Comparator<? super T> cmp) {
        if (arr == null || arr.length == 0)
            throw new IllegalArgumentException("No data to search in");
        if (k < 0 || k >= arr.length)
            throw new IndexOutOfBoundsException("k is out of range");
        return selectInPlace(arr, 0, arr.length - 1, k, cmp);
    }

    /**
     * Selects the index of the k-th smallest element in the array within the given range.
     * The selection is deterministic and in-place, using the Median of Medians algorithm.
     *
     * @param arr   the array to search
     * @param left  the starting index of the range (inclusive)
     * @param right the ending index of the range (inclusive)
     * @param k     the index (0-based) of the element to find within the range
     * @param cmp   the comparator defining the element ordering
     * @param <T>   the type of elements in the array
     * @return the index of the k-th smallest element in the original array
     * @throws IllegalArgumentException  if the array is null or empty
     * @throws IndexOutOfBoundsException if k is out of the [left, right] range
     */
    public static <T> int selectIndex(T[] arr, int left, int right, int k, Comparator<? super T> cmp) {
        if (arr == null || arr.length == 0)
            throw new IllegalArgumentException("No data to search in");
        if (k < left || k > right)
            throw new IndexOutOfBoundsException("k is out of range");
        return selectIndexInPlace(arr, left, right, k, cmp);
    }

    /**
     * Internal method that recursively finds the index of the k-th smallest element in-place.
     * It partitions the array around a pivot chosen via Median of Medians until the k-th element is located.
     *
     * @param a     the array to search
     * @param left  the starting index of the range (inclusive)
     * @param right the ending index of the range (inclusive)
     * @param k     the index (0-based) of the element to find within the range
     * @param cmp   the comparator defining the element ordering
     * @param <T>   the type of elements in the array
     * @return the index of the k-th smallest element in the array
     */
    private static <T> int selectIndexInPlace(T[] a, int left, int right, int k, Comparator<? super T> cmp) {
        while (true) {
            if (left == right) return left;

            int pivotIndex = pivotIndexByMedianOfMedians(a, left, right, cmp);
            pivotIndex = partition(a, left, right, pivotIndex, cmp);

            if (k == pivotIndex) return k;
            else if (k < pivotIndex) right = pivotIndex - 1;
            else left = pivotIndex + 1;
        }
    }

    /**
     * Recursive in-place selection algorithm.
     * <p>
     * Logic:
     * 1. Choose pivot using Median of Medians.
     * 2. Partition array around pivot.
     * 3. Recurse into the side containing k.
     *
     * @return k-th smallest element
     * Complexity: O(n) worst-case
     */
    private static <T> T selectInPlace(T[] a, int left, int right, int k, Comparator<? super T> cmp) {
        while (true) {
            if (left == right) return a[left]; // only one element

            int pivotIndex = pivotIndexByMedianOfMedians(a, left, right, cmp);
            pivotIndex = partition(a, left, right, pivotIndex, cmp);

            if (k == pivotIndex) return a[k];  // found k
            else if (k < pivotIndex) right = pivotIndex - 1;  // search left
            else left = pivotIndex + 1;  // search right
        }
    }


    /**
     * Partitions the array around a pivot.
     * <p>
     * Logic: all elements < pivot go left, all > pivot go right.
     *
     * @return final pivot index
     * Complexity: O(n)
     */
    private static <T> int partition(T[] a, int left, int right, int pivotIndex, Comparator<? super T> cmp) {
        T pivotValue = a[pivotIndex];
        swap(a, pivotIndex, right); // move pivot to end
        int store = left;
        for (int i = left; i < right; i++) {
            if (cmp.compare(a[i], pivotValue) < 0) {
                swap(a, store, i);
                store++;
            }
        }
        swap(a, store, right); // move pivot to its final place
        return store;
    }

    /**
     * Chooses a pivot using Median of Medians strategy.
     * <p>
     * Logic:
     * 1. Divide array into groups of 5.
     * 2. Sort each group and move its median to the front.
     * 3. Recursively select median of these medians as pivot.
     * <p>
     * Complexity: O(n)
     */
    private static <T> int pivotIndexByMedianOfMedians(T[] a, int left, int right, Comparator<? super T> cmp) {
        int write = left;

        // process groups of 5 elements
        for (int i = left; i <= right; i += 5) {
            int subRight = Math.min(i + 4, right);
            insertionSort(a, i, subRight, cmp);
            int median = i + (subRight - i) / 2;
            swap(a, write, median); // move group median to front
            write++;
        }

        int numMedians = write - left;
        if (numMedians == 1) return left;

        // recursively find median of medians
        T medOfMeds = selectInPlace(a, left, left + numMedians - 1, left + numMedians / 2, cmp);

        // locate pivot index
        for (int i = left; i < left + numMedians; i++) {
            if (cmp.compare(a[i], medOfMeds) == 0) return i;
        }
        return left;
    }

    /**
     * Simple insertion sort for small segments (≤5 elements).
     * Complexity: O(n) for small n
     */
    private static <T> void insertionSort(T[] a, int l, int r, Comparator<? super T> cmp) {
        for (int i = l + 1; i <= r; i++) {
            T key = a[i];
            int j = i - 1;
            while (j >= l && cmp.compare(a[j], key) > 0) {
                a[j + 1] = a[j];
                j--;
            }
            a[j + 1] = key;
        }
    }

    /**
     * Swaps two elements in an array.
     */
    private static <T> void swap(T[] a, int i, int j) {
        if (i == j) return;
        T t = a[i];
        a[i] = a[j];
        a[j] = t;
    }
}
