package model;

import java.util.Comparator;
import java.util.List;


/**
 * Implements the First Fit Decreasing (FFD) packing strategy.
 * This strategy first sorts the allocation rows by descending weight,
 * then applies the First Fit algorithm to pack them into trolleys.
 */
public class FFDPacker {

    /**
     * Packs a list of allocation rows into trolleys using the First Fit Decreasing strategy.
     * Allocation rows are first sorted by descending allocated weight, then packed using First Fit.
     *
     * @param allocationRowList the list of allocation rows to be packed
     * @param trolleyWeight     the maximum weight capacity of each trolley
     * @param order             the order associated with the allocation rows
     */
    public static List<Trolley> pack(List<AllocationRow> allocationRowList, int trolleyWeight, Order order) {
        allocationRowList.sort(Comparator.comparingDouble(AllocationRow::getAllocatedWeight).reversed());

        return FFPacker.pack(allocationRowList, trolleyWeight, order);
    }
}
