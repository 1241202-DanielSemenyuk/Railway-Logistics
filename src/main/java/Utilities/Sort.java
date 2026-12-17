package Utilities;

import java.util.ArrayList;
import java.util.List;

/**
 * Utility class providing a generic implementation of the Merge Sort algorithm.
 * <p>
 * Supports sorting any {@link Comparable} type in ascending natural order.
 * </p>
 *
 * @since 1.0
 */
public final class Sort {

    private Sort() {
        // Prevent instantiation of this utility class
    }

    /**
     * Merges two sorted sublists into a single sorted section within the given list.
     *
     * @param list  the list containing the sublists to merge
     * @param left  the starting index of the first sublist
     * @param mid   the starting index of the second sublist
     * @param right the ending index (exclusive) of the second sublist
     * @param <T>   the type of elements to sort
     */
    private static <T extends Comparable<? super T>> void merge(List<T> list, int left, int mid, int right) {
        int n1 = mid - left;
        int n2 = right - mid;

        List<T> tempLeft = new ArrayList<>(n1);
        List<T> tempRight = new ArrayList<>(n2);

        // Copy data into temporary lists
        for (int i = 0; i < n1; i++) tempLeft.add(list.get(left + i));
        for (int j = 0; j < n2; j++) tempRight.add(list.get(mid + j));

        int i = 0, j = 0, k = left;

        // Merge the temporary lists back into the original list
        while (i < n1 && j < n2) {
            if (tempLeft.get(i).compareTo(tempRight.get(j)) <= 0) {
                list.set(k++, tempLeft.get(i++));
            } else {
                list.set(k++, tempRight.get(j++));
            }
        }

        // Copy remaining elements, if any
        while (i < n1) list.set(k++, tempLeft.get(i++));
        while (j < n2) list.set(k++, tempRight.get(j++));
    }

    /**
     * Recursively sorts the specified portion of the list using the merge sort algorithm.
     *
     * @param list  the list to sort
     * @param left  the starting index (inclusive)
     * @param right the ending index (exclusive)
     * @param <T>   the type of elements to sort
     */
    public static <T extends Comparable<? super T>> void mergeSort(List<T> list, int left, int right) {
        if (right - left <= 1) return; // base case

        int mid = (left + right) / 2;

        mergeSort(list, left, mid);
        mergeSort(list, mid, right);

        merge(list, left, mid, right);
    }

    /**
     * Convenience method that sorts an entire list in ascending order using merge sort.
     *
     * @param list the list to sort
     * @param <T>  the type of elements to sort
     */
    public static <T extends Comparable<? super T>> void mergeSort(List<T> list) {
        if (list == null || list.size() < 2) return;
        mergeSort(list, 0, list.size());
    }
}
