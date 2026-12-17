package model;

import java.util.ArrayList;
import java.util.List;


/**
 * The TrolleyPacker class is responsible for packing allocation rows into trolleys
 * using different packing heuristics. It delegates the packing logic to specific
 * packing strategy classes based on the selected heuristic.
 */
public class TrolleyPacker {

    /**
     * The maximum weight capacity of each trolley.
     */
    private final int trolleyWeight;

    /**
     * The packing heuristic to be used:
     * 1 - First Fit
     * 2 - First Fit Decreasing
     * 3 - Best Fit Decreasing
     */
    private final int packingHeuristic;


    /**
     * Constructs a TrolleyPacker with the specified trolley weight and packing heuristic.
     *
     * @param trolleyWeight     the maximum weight capacity of each trolley
     * @param packingHeuristic  the packing strategy to use (1: FF, 2: FFD, 3: BFD)
     */
    public TrolleyPacker(int trolleyWeight, int packingHeuristic){
        this.trolleyWeight = trolleyWeight;
        this.packingHeuristic = packingHeuristic;
    }


    /**
     * Packs the allocation rows into trolleys using the selected packing heuristic.
     * Delegates the packing logic to the appropriate strategy class.
     *
     * @param allocationRowList the list of allocation rows to be packed
     * @param order             the order associated with the allocation rows
     */
    public List<Trolley> packTrolleys(List<AllocationRow> allocationRowList, Order order) {

        List<Trolley> trolleys = new ArrayList<>();
        switch (packingHeuristic) {
            case 1 -> trolleys = FFPacker.pack(allocationRowList, trolleyWeight, order);
            case 2 -> trolleys =FFDPacker.pack(allocationRowList, trolleyWeight, order);
            case 3 -> trolleys =BFDPacker.pack(allocationRowList, trolleyWeight, order);
            default -> System.out.println("Invalid packing heuristic selected.");
        }
        return trolleys;
    }

}
