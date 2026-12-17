package Controller;

import model.*;
import repository.OrderLineRepository;
import repository.OrderRepository;
import repository.WarehouseRepository;
import warehouseMngt.PickingRoute.PickingPlanner;

import java.util.List;
import java.util.Map;

public class OrderEligibilityAllocationController {
    private final OrderRepository orderRepo;
    private final OrderLineRepository orderLineRepo;
    private final WarehouseRepository warehouseRepo;

    public OrderEligibilityAllocationController() {
        orderRepo = OrderRepository.getInstance();
        orderLineRepo = OrderLineRepository.getInstance();
        warehouseRepo = WarehouseRepository.getInstance();
    }

    public void processOrders(int trolleyWeight,int packingHeuristic) {
        List<Order> processedOrders = getProcessedOrders();
        Map<String, List<OrderLine>> orderLines = getOrderLines();
        List<Warehouse> warehouses = getWarehouses();

        EligibilityAllocation eligibilityAllocation = new EligibilityAllocation(processedOrders, orderLines, warehouses);
        List<Trolley> trolleys = eligibilityAllocation.processOrders(trolleyWeight,packingHeuristic);
        PickingPlanner.planTheRoute(trolleys);
    }

    private List<Warehouse> getWarehouses() {
        return warehouseRepo.getWarehouses();
    }

    private Map<String, List<OrderLine>> getOrderLines() {
        return orderLineRepo.getAllOrderLines();
    }

    private List<Order> getProcessedOrders() {
        return orderRepo.getProcessedOrders();
    }

}
