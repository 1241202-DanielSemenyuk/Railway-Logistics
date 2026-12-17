package model;

import repository.OrderLineRepository;
import repository.OrderRepository;
import repository.WarehouseRepository;

import java.util.*;

/**
 * The EligibilityAllocation class is responsible for processing orders and determining
 * the eligibility of each order line based on warehouse stock availability.
 * It also generates a picking plan using a trolley packing heuristic.
 */
public class EligibilityAllocation {

    /**
     * The list of orders to be processed for eligibility and allocation.
     */
    private final List<Order> processedOrders;


    /**
     * A map linking each order ID to its corresponding list of order lines.
     * Used to retrieve and process individual boxes within each order.
     */
    private final Map<String, List<OrderLine>> orderLines;

    /**
     * The list of warehouses available for checking item eligibility and stock allocation.
     */
    private final List<Warehouse> warehouses;

    /**
     * Constructs an EligibilityAllocation instance with the given orders, order lines, and warehouses.
     *
     * @param orders      List of orders to be processed.
     * @param orderLines  Map of order IDs to their corresponding list of order lines.
     * @param warehouses  List of warehouses used for eligibility checks.
     */
    public EligibilityAllocation(List<Order> orders, Map<String, List<OrderLine>> orderLines, List<Warehouse> warehouses) {
        this.processedOrders = orders;
        this.orderLines = orderLines;
        this.warehouses = warehouses;
    }


    /**
     * Retrieves the list of order lines associated with a specific order ID.
     *
     * @param orderId The ID of the order.
     * @return A list of OrderLine objects if the order ID exists; otherwise, null.
     */
    private List<OrderLine> getOrderLinesByOrderId(String orderId) {
        if(orderLines.containsKey(orderId)){
            return new ArrayList<OrderLine>(orderLines.get(orderId));
        }else{
            System.out.println("Order Id " + orderId + "does not exist!");
            return null;
        }
    }

    /**
     * Checks the eligibility of a specific SKU and quantity across all warehouses.
     *
     * @param sku        The SKU of the item to check.
     * @param qty        The requested quantity.
     * @param warehouses The list of warehouses to check.
     * @return The remaining quantity that could not be allocated.
     *         - 0 means fully eligible
     *         - less than qty means partially eligible
     *         - equal to qty means undispatchable
     */
    private int checkEligibility(String sku,int qty, List<Warehouse> warehouses,List<AllocationRow> allocationRowList,Order order, OrderLine line) {
        int remainingQty = qty;

        for (Warehouse w : warehouses) {

            remainingQty = w.checkItemEligibility(sku, qty,allocationRowList,order,line);

            if (remainingQty == 0) return 0; // Fully eligible
        }

        //if return == qty then undispatchable
        //if return < qty then partial
        return Math.min(remainingQty, qty);

    }

    /**
     * Processes all eligible orders by checking each order line against warehouse stock.
     * Updates the quantity of each order line according to eligibility and prints a summary:
     * - ELIGIBLE: fully available
     * - PARTIALLY ELIGIBLE: partially available
     * - UNDISPATCHABLE: not available
     */
    public List<Trolley> processOrders (int trolleyWeight,int packingHeuristic) {
        int eligibilityStatus;
        List<Trolley> trolleys = new ArrayList<>();

        for (Order order : processedOrders) {

            List<AllocationRow> allocationRowList = new LinkedList<AllocationRow>();
            List<OrderLine> lines = getOrderLinesByOrderId(order.getOrderId());

            if (lines == null || lines.isEmpty()) continue;

            System.out.println("\n──────────────────────────────────────────────");
            System.out.printf("Order ID: %s%n", order.getOrderId());

            for (OrderLine line : lines) {

                eligibilityStatus = checkEligibility(line.getSku(), line.getQty(), warehouses,allocationRowList,order,line);

                if (eligibilityStatus == 0) {
                    line.setQty(0); // Eligible
                    System.out.printf(
                            "Line: %d | SKU: %s --> ELIGIBLE%n",
                            line.getLineNo(), line.getSku()
                    );
                }
                else if (eligibilityStatus < line.getQty()) {
                    line.setQty(eligibilityStatus); // partial
                    System.out.printf(
                            "Line: %d | SKU: %s --> PARTIALLY ELIGIBLE (Remaining Qty: %d)%n",
                            line.getLineNo(), line.getSku(), eligibilityStatus
                    );
                }
                else {
                    // Don't update qty because it's undispatchable
                    System.out.printf(
                            "Line: %d | SKU: %s --> UNDISPATCHABLE%n",
                            line.getLineNo(), line.getSku()
                    );
                }

            }
            trolleys.addAll(pickingPlan(trolleyWeight, packingHeuristic, allocationRowList,order));
            System.out.println("──────────────────────────────────────────────");
        }
        return trolleys;
    }


    /**
     * Generates a picking plan using the TrolleyPacker class based on the allocation rows.
     *
     * @param trolleyWeight     The maximum weight capacity of a trolley.
     * @param packingHeuristic  The heuristic used for packing items.
     * @param allocationRowList The list of allocation rows to be packed.
     * @param order             The order being processed.
     */
    private List<Trolley> pickingPlan(int trolleyWeight, int packingHeuristic, List<AllocationRow> allocationRowList,Order order) {

        TrolleyPacker trolleyPacker = new TrolleyPacker(trolleyWeight, packingHeuristic);
        return trolleyPacker.packTrolleys(allocationRowList,order);

    }


    /**
     * Returns the list of processed orders.
     *
     * @return List of processed Order objects.
     */
    public List<Order> getProcessedOrders() {
        return processedOrders;
    }

    /**
     * Returns the map of order lines.
     *
     * @return Map of order IDs to their corresponding list of OrderLine objects.
     */
    public Map<String, List<OrderLine>> getOrderLines() {
        return orderLines;
    }


    /**
     * Returns the list of warehouses.
     *
     * @return List of Warehouse objects.
     */
    public List<Warehouse> getWarehouses() {
        return warehouses;
    }

}
