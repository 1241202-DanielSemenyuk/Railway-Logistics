package model;

import java.util.ArrayList;
import java.util.List;


/**
 * Implements the First Fit packing strategy for allocating boxes into trolleys.
 * Boxes are placed into the first available trolley that has enough capacity.
 * If no existing trolley can accommodate the box, a new trolley is created.
 */
public class FFPacker {


    /**
     * Packs a list of allocation rows into trolleys using the First Fit strategy.
     * Each box is placed into the first trolley that has enough remaining capacity.
     * If no trolley can fit the box, a new trolley is created.
     * Prints a summary of the packing results including trolley utilization and contents.
     *
     * @param allocationRowList the list of allocation rows to be packed
     * @param trolleyWeight     the maximum weight capacity of each trolley
     * @param order             the order associated with the allocation rows
     * @throws IllegalArgumentException if a box's unit weight exceeds the trolley capacity
     */
    public static List<Trolley> pack(List<AllocationRow> allocationRowList, int trolleyWeight, Order order) {
        List<Trolley> trolleys = new ArrayList<>();

        for (AllocationRow originalRow : allocationRowList) {
            String orderId = originalRow.getOrderID();
            int lineNum = originalRow.getLineNum();
            Box box = originalRow.getBox();
            int remainingQty = originalRow.getQtyAllocated();
            double unitWeight = box.getContent().getUnitWeight();

            while (remainingQty > 0) {
                boolean placedAny = false;

                // 1) tentar preencher trolleys existentes (First Fit)
                for (Trolley trolley : trolleys) {
                    double availableWeight = trolley.getMaxWeight() - trolley.getCurrentWeight();
                    if (availableWeight <= 0) continue;

                    int fitQty = (int) Math.floor(availableWeight / unitWeight);
                    if (fitQty <= 0) continue;

                    int qtyToPlace = Math.min(remainingQty, fitQty);
                    AllocationRow partRow = new AllocationRow(orderId, lineNum, box, qtyToPlace);

                    if (trolley.addBox(partRow)) {
                        remainingQty -= qtyToPlace;
                        placedAny = true;
                        if (remainingQty == 0) break;
                    }
                }

                if (remainingQty == 0) break;

                // 2) criar novo trolley se ainda resta quantidade
                Trolley newTrolley = new Trolley(trolleyWeight);
                double newAvailable = newTrolley.getMaxWeight() - newTrolley.getCurrentWeight();
                int fitQtyInNew = (int) Math.floor(newAvailable / unitWeight);

                if (fitQtyInNew <= 0) {
                    throw new IllegalArgumentException("Unit weight (" + unitWeight + ") of box "
                            + box.getBoxID() + " exceeds trolley capacity (" + trolleyWeight + ").");
                }

                int qtyToPlaceInNew = Math.min(remainingQty, fitQtyInNew);
                AllocationRow partRowNew = new AllocationRow(orderId, lineNum, box, qtyToPlaceInNew);

                newTrolley.addBox(partRowNew);
                trolleys.add(newTrolley);
                remainingQty -= qtyToPlaceInNew;
            }
        }
        System.out.println("\nPacking trolleys for Order ID: " + order.getOrderId()
                + " with Trolley Weight: " + trolleyWeight + "\n");

        for (int i = 0; i < trolleys.size(); i++) {
            Trolley trolley = trolleys.get(i);
            double utilisation = (trolley.getCurrentWeight() / trolley.getMaxWeight()) * 100.0;

            System.out.printf("Trolley %d - %.0f%% full | Total Weight: %.2f / %.2f kg%n",
                    (i + 1), utilisation, trolley.getCurrentWeight(), trolley.getMaxWeight());

            for (AllocationRow row : trolley.getAllocationRows()) {
                Box box = row.getBox();
                System.out.printf("  Order: %s | Line: %d | Aisle: %d | Bay: %d | Box: %s | SKU: %s | Qty: %d | Weight: %.2f%n",
                        row.getOrderID(),
                        row.getLineNum(),
                        box.getCoordinate().getAisleNum(),
                        box.getCoordinate().getBayNum(),
                        box.getBoxID(),
                        box.getContent().getSku(),
                        row.getQtyAllocated(),
                        row.getAllocatedWeight());
            }
            System.out.println();
        }
        return trolleys;
    }
}
