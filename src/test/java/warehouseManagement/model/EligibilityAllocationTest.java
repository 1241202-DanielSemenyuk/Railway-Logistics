package warehouseManagement.model;

import Controller.WagonUnloadingController;
import bootstrap.Bootstrap;
import model.EligibilityAllocation;
import model.Order;
import model.OrderLine;
import model.Warehouse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import repository.OrderLineRepository;
import repository.OrderRepository;
import repository.WarehouseRepository;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class EligibilityAllocationTest {

    @BeforeEach
    void setup() {
        // seed real data so tests use preloaded domain objects
        Bootstrap bootstrap = new Bootstrap();
        bootstrap.loadData();

        // unloads the cargo loaded from bootstrap
        WagonUnloadingController unloadingController = new WagonUnloadingController();
        unloadingController.unloadCargo();

    }

    @Test
    void testConstructor() {
        // Arrange
        Order order1 = new Order("ORD001", LocalDateTime.now(), 1);
        Order order2 = new Order("ORD002", LocalDateTime.now().plusDays(1), 2);
        List<Order> orders = Arrays.asList(order1, order2);

        OrderLine line1 = new OrderLine("ORD001", 1, "SKU001", 10);
        OrderLine line2 = new OrderLine("ORD002", 2, "SKU002", 5);
        Map<String, List<OrderLine>> orderLines = new HashMap<>();
        orderLines.put("ORD001", Collections.singletonList(line1));
        orderLines.put("ORD002", Collections.singletonList(line2));

        Warehouse warehouse1 = new Warehouse("W1", 1, 1, 10);
        Warehouse warehouse2 = new Warehouse("W2", 2, 2, 20);
        List<Warehouse> warehouses = Arrays.asList(warehouse1, warehouse2);

        // Act
        EligibilityAllocation eligibilityAllocation = new EligibilityAllocation(orders, orderLines, warehouses);

        // Assert
        assertNotNull(eligibilityAllocation, "EligibilityAllocation object should not be null");
        assertEquals(orders, eligibilityAllocation.getProcessedOrders(),
                "Orders should be correctly assigned");
        assertEquals(orderLines, eligibilityAllocation.getOrderLines(),
                "Order lines should be correctly assigned");
        assertEquals(warehouses, eligibilityAllocation.getWarehouses(),
                "Warehouses should be correctly assigned");

        // Additional safety checks
        assertEquals(2, eligibilityAllocation.getProcessedOrders().size(),
                "There should be 2 processed orders");
        assertTrue(eligibilityAllocation.getOrderLines().containsKey("ORD001"),
                "The key ORD001 should be present in orderLines");
    }

    @Test
    void testGetOrderLinesByOrderId() throws Exception {
        // Arrange
        Order order1 = new Order("ORD001", LocalDateTime.now(), 1);
        Order order2 = new Order("ORD002", LocalDateTime.now().plusDays(1), 2);
        List<Order> orders = Arrays.asList(order1, order2);

        OrderLine line1 = new OrderLine("ORD001", 1, "SKU001", 10);
        OrderLine line2 = new OrderLine("ORD002", 2, "SKU002", 5);
        Map<String, List<OrderLine>> orderLines = new HashMap<>();
        orderLines.put("ORD001", Collections.singletonList(line1));
        orderLines.put("ORD002", Collections.singletonList(line2));

        Warehouse warehouse1 = new Warehouse("W1", 1, 1, 10);
        Warehouse warehouse2 = new Warehouse("W2", 2, 2, 20);
        List<Warehouse> warehouses = Arrays.asList(warehouse1, warehouse2);

        EligibilityAllocation eligibilityAllocation = new EligibilityAllocation(orders, orderLines, warehouses);

        // Access the private method using reflection
        var method = EligibilityAllocation.class.getDeclaredMethod("getOrderLinesByOrderId", String.class);
        method.setAccessible(true);

        // Act
        @SuppressWarnings("unchecked")
        List<OrderLine> result = (List<OrderLine>) method.invoke(eligibilityAllocation, "ORD001");

        // Assert
        assertNotNull(result, "The returned list should not be null for a valid orderId");
        assertEquals(1, result.size(), "There should be exactly one order line for ORD001");
        assertEquals("SKU001", result.getFirst().getSku(), "The SKU of the order line should be SKU001");

        // Act & Assert for non-existing orderId
        List<OrderLine> resultNull = (List<OrderLine>) method.invoke(eligibilityAllocation, "ORD999");
        assertNull(resultNull, "Should return null for a non-existent orderId");
    }



}
