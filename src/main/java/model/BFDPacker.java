package model;

import java.util.ArrayList;
import java.util.List;


/**
 * Implements the Best Fit Decreasing (BFD) packing strategy.
 * This strategy sorts allocation rows by descending total weight and places each item
 * into the trolley that will leave the least remaining space after placement.
 * If no suitable trolley is found, a new one is created.
 */
public class BFDPacker {

    /**
     * Packs a list of allocation rows into trolleys using the Best Fit Decreasing strategy.
     * Allocation rows are first sorted by descending total weight (quantity × unit weight),
     * then placed into the trolley that minimizes remaining space.
     * If no existing trolley can accommodate the item, a new trolley is created.
     * Prints a summary of trolley utilization and contents.
     *
     * @param allocationRowList the list of allocation rows to be packed
     * @param trolleyWeight     the maximum weight capacity of each trolley
     * @param order             the order associated with the allocation rows
     * @throws IllegalArgumentException if a box's unit weight exceeds the trolley capacity
     */
    public static List<Trolley> pack(List<AllocationRow> allocationRowList, int trolleyWeight, Order order) {
        // ordenar desc pelo peso total da linha
        allocationRowList.sort((a, b) -> Double.compare(
                b.getQtyAllocated() * b.getBox().getContent().getUnitWeight(),
                a.getQtyAllocated() * a.getBox().getContent().getUnitWeight()
        ));

        List<Trolley> trolleys = new ArrayList<>();

        for (AllocationRow originalRow : allocationRowList) {
            String orderId = originalRow.getOrderID();
            int lineNum = originalRow.getLineNum();
            Box box = originalRow.getBox();
            int remainingQty = originalRow.getQtyAllocated();
            double unitWeight = box.getContent().getUnitWeight();

            while (remainingQty > 0) {
                Trolley bestTrolley = null;
                int qtyToPlaceInBest = 0;
                double minRemainingSpace = Double.MAX_VALUE;

                for (Trolley trolley : trolleys) {
                    double availableWeight = trolley.getMaxWeight() - trolley.getCurrentWeight();
                    int fitQty = (int) Math.floor(availableWeight / unitWeight);
                    if (fitQty <= 0) continue;

                    int qtyToPlace = Math.min(remainingQty, fitQty);
                    double remainingSpace = availableWeight - (qtyToPlace * unitWeight);

                    if (remainingSpace < minRemainingSpace) {
                        minRemainingSpace = remainingSpace;
                        bestTrolley = trolley;
                        qtyToPlaceInBest = qtyToPlace;
                    }
                }

                if (bestTrolley == null) {
                    bestTrolley = new Trolley(trolleyWeight);
                    int fitQtyInNew = (int) Math.floor(bestTrolley.getMaxWeight() / unitWeight);

                    if (fitQtyInNew <= 0) {
                        throw new IllegalArgumentException("Unit weight (" + unitWeight + ") of box "
                                + box.getBoxID() + " exceeds trolley capacity (" + trolleyWeight + ").");
                    }

                    qtyToPlaceInBest = Math.min(remainingQty, fitQtyInNew);
                    trolleys.add(bestTrolley);
                }

                AllocationRow partRow = new AllocationRow(orderId, lineNum, box, qtyToPlaceInBest);
                bestTrolley.addBox(partRow);
                remainingQty -= qtyToPlaceInBest;
            }
        }

        // 5) imprimir resultados
        System.out.println("Packing trolleys for Order ID: " + order.getOrderId()
                + " with Trolley Weight: " + trolleyWeight + "KG\n");

        for (int i = 0; i < trolleys.size(); i++) {
            Trolley trolley = trolleys.get(i);
            double utilization = trolley.getCurrentWeight() / trolley.getMaxWeight() * 100;
            System.out.printf("Trolley %d - %.0f%% full | Total Weight: %.2f / %.2f kg\n",
                    i + 1, utilization, trolley.getCurrentWeight(), trolley.getMaxWeight());

            for (AllocationRow row : trolley.getAllocationRows()) {
                Box box = row.getBox();
                double totalWeight = row.getQtyAllocated() * box.getContent().getUnitWeight();
                System.out.printf("  Order: %s | Line: %d | Aisle: %d | Bay: %d | Box: %s | SKU: %s | Qty: %d | Weight: %.2f\n",
                        row.getOrderID(), row.getLineNum(),
                        box.getCoordinate().getAisleNum(), box.getCoordinate().getBayNum(),
                        box.getBoxID(), box.getContent().getSku(),
                        row.getQtyAllocated(), totalWeight);
            }
            System.out.println();
        }
        System.out.println("──────────────────────────────────────────────");
        return trolleys;
    }

}
