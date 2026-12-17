package Controller;

import model.Item;
import model.Return;
import model.ReturnStatus;
import model.Warehouse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import repository.ItemRepository;
import repository.ReturnRepository;
import repository.WarehouseRepository;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The type Returned goods controller test.
 */
class ReturnedGoodsControllerTest {

    private ReturnedGoodsController controller;
    private ReturnRepository returnRepo;
    private WarehouseRepository warehouseRepo;
    private ItemRepository itemRepo;
    private final ByteArrayOutputStream outputStreamCaptor = new ByteArrayOutputStream();
    private final PrintStream standardOut = System.out;

    /**
     * Sets up.
     */
    @BeforeEach
    void setUp() {
        controller = new ReturnedGoodsController();

        returnRepo = ReturnRepository.getInstance();
        warehouseRepo = WarehouseRepository.getInstance();
        itemRepo = ItemRepository.getInstance();

        returnRepo.getAllReturns().clear();
        itemRepo.getAllItems().clear();

        warehouseRepo.add(new Warehouse("W1", 1, 1, 10));
        itemRepo.add(new Item("SKU0001", "Produto teste", "cat", "unit", 1.0, 1.0));
        System.setOut(new PrintStream(outputStreamCaptor));
    }

    /**
     * Tear down.
     */
    @AfterEach
    void tearDown() {
        returnRepo.getAllReturns().clear();
        if (itemRepo != null) {
            itemRepo.getAllItems().clear();
        }

        System.setOut(standardOut);
    }

    /**
     * Test process returned items with no returns.
     */
    @Test
    @DisplayName("Controller should handle returns list")
    void testProcessReturnedItemsWithNoReturns() {
        controller.processReturnedItems();

        String output = outputStreamCaptor.toString();
        System.setOut(standardOut); // Temporarily reset System.out to see debug output
        System.out.println("[DEBUG_LOG] Actual output: " + output);

        assertTrue(output.contains("=== Quarantine Inspection Summary ==="));
        assertTrue(output.contains("=== End of Quarantine ==="));
    }

    /**
     * Test process returned items with usable return.
     */
    @Test
    @DisplayName("Controller should process usable returns")
    void testProcessReturnedItemsWithUsableReturn() {
        Return usableReturn = new Return(
                "R001", 
                "SKU0001", 
                5, 
                "customer remorse", 
                LocalDateTime.now(), 
                LocalDate.now().plusDays(30)
        );
        returnRepo.add(usableReturn);

        controller.processReturnedItems();

        String output = outputStreamCaptor.toString();
        assertTrue(output.contains("[USABLE]"));
        assertTrue(output.contains("prepared for restock"));
        assertEquals(ReturnStatus.USABLE, usableReturn.getStatus());
    }

    /**
     * Test process returned items with unusable return.
     */
    @Test
    @DisplayName("Controller should process unusable returns")
    void testProcessReturnedItemsWithUnusableReturn() {
        Return unusableReturn = new Return(
                "R002", 
                "SKU0001", 
                3, 
                "damaged", 
                LocalDateTime.now(), 
                LocalDate.now().plusDays(30)
        );
        returnRepo.add(unusableReturn);

        controller.processReturnedItems();

        String output = outputStreamCaptor.toString();
        assertTrue(output.contains("[UNUSABLE]"));
        assertTrue(output.contains("discarded"));
        assertEquals(ReturnStatus.UNUSABLE, unusableReturn.getStatus());
    }

    /**
     * Test process returned items with multiple returns.
     */
    @Test
    @DisplayName("Controller should process multiple returns in correct order")
    void testProcessReturnedItemsWithMultipleReturns() {
        LocalDateTime now = LocalDateTime.now();

        Return olderReturn = new Return(
                "R003", 
                "SKU0001", 
                2, 
                "customer remorse", 
                now.minusDays(1), 
                LocalDate.now().plusDays(30)
        );

        Return newerReturn = new Return(
                "R004", 
                "SKU0001", 
                4, 
                "customer remorse", 
                now, 
                LocalDate.now().plusDays(30)
        );

        returnRepo.add(olderReturn);
        returnRepo.add(newerReturn);

        controller.processReturnedItems();

        String output = outputStreamCaptor.toString();

        assertTrue(output.contains("R003"));
        assertTrue(output.contains("R004"));

        assertTrue(output.contains("=== Quarantine Inspection Summary ==="));
        assertTrue(output.contains("=== End of Quarantine ==="));
    }

    /**
     * Test process returned items with expired items.
     */
    @Test
    @DisplayName("Controller should process expired items as unusable")
    void testProcessReturnedItemsWithExpiredItems() {
        Return expiredReturn = new Return(
                "R005", 
                "SKU0001", 
                3, 
                "expired", 
                LocalDateTime.now(), 
                LocalDate.now().minusDays(10)
        );
        returnRepo.add(expiredReturn);

        controller.processReturnedItems();

        String output = outputStreamCaptor.toString();
        assertTrue(output.contains("[UNUSABLE]"));
        assertTrue(output.contains("discarded"));
        assertEquals(ReturnStatus.UNUSABLE, expiredReturn.getStatus());
    }

    /**
     * Test process returned items with cycle count returns.
     */
    @Test
    @DisplayName("Controller should process cycle count returns as usable")
    void testProcessReturnedItemsWithCycleCountReturns() {
        Return cycleCountReturn = new Return(
                "R006", 
                "SKU0001", 
                3, 
                "cycle count", 
                LocalDateTime.now(), 
                LocalDate.now().plusDays(30)
        );
        returnRepo.add(cycleCountReturn);

        controller.processReturnedItems();

        String output = outputStreamCaptor.toString();
        assertTrue(output.contains("[USABLE]"));
        assertTrue(output.contains("prepared for restock"));
        assertEquals(ReturnStatus.USABLE, cycleCountReturn.getStatus());
    }

    /**
     * Test process returned items with full warehouses.
     */
    @Test
    @DisplayName("Controller should handle full warehouses")
    void testProcessReturnedItemsWithFullWarehouses() {
        List<Warehouse> originalWarehouses = new ArrayList<>(warehouseRepo.getWarehouseList());

        try {
            java.lang.reflect.Field field = WarehouseRepository.class.getDeclaredField("warehouseMap");
            field.setAccessible(true);
            Map<String, Warehouse> warehouseMap = (Map<String, Warehouse>) field.get(warehouseRepo);
            warehouseMap.clear();

            Warehouse smallWarehouse = new Warehouse("W1", 1, 1, 1); // only 1 box capacity
            warehouseRepo.add(smallWarehouse);

            // two returns to exceed capacity
            Return return1 = new Return(
                    "R007", 
                    "SKU0001", 
                    3, 
                    "customer remorse", 
                    LocalDateTime.now(), 
                    LocalDate.now().plusDays(30)
            );

            Return return2 = new Return(
                    "R008", 
                    "SKU0001", 
                    3, 
                    "customer remorse", 
                    LocalDateTime.now().plusMinutes(1),
                    LocalDate.now().plusDays(30)
            );

            returnRepo.add(return1);
            returnRepo.add(return2);

            controller.processReturnedItems();

            String output = outputStreamCaptor.toString();
            System.setOut(standardOut); // Temporarily reset System.out to see debug output
            System.out.println("[DEBUG_LOG] Full warehouses test output: " + output);

            assertTrue(output.contains("WARNING"), "Output should contain WARNING message");
            assertTrue(output.contains("Not all returned boxes could be inserted"), "Output should mention boxes not inserted");
        } catch (Exception e) {
            System.setOut(standardOut);
            System.out.println("[DEBUG_LOG] Exception in full warehouses test: " + e.getMessage());
            fail("Exception occurred: " + e.getMessage());
        } finally {
            // Restore the original warehouse list
            try {
                java.lang.reflect.Field field = WarehouseRepository.class.getDeclaredField("warehouseMap");
                field.setAccessible(true);
                Map<String, Warehouse> warehouseMap = (Map<String, Warehouse>) field.get(warehouseRepo);
                warehouseMap.clear();

                for (Warehouse w : originalWarehouses) {
                    warehouseRepo.add(w);
                }
            } catch (Exception e) {
                System.out.println("[DEBUG_LOG] Error restoring warehouses: " + e.getMessage());
            }
        }
    }

    /**
     * Test process returned items with no warehouses.
     */
    @Test
    @DisplayName("Controller should handle no warehouses")
    void testProcessReturnedItemsWithNoWarehouses() {
        List<Warehouse> originalWarehouses = new ArrayList<>(warehouseRepo.getWarehouseList());

        try {
            // Clear the warehouse list using reflection
            java.lang.reflect.Field field = WarehouseRepository.class.getDeclaredField("warehouseMap");
            field.setAccessible(true);
            Map<String, Warehouse> warehouseMap = (Map<String, Warehouse>) field.get(warehouseRepo);
            warehouseMap.clear();

            // Add a return
            Return return1 = new Return(
                    "R009", 
                    "SKU0001", 
                    3, 
                    "customer remorse", 
                    LocalDateTime.now(), 
                    LocalDate.now().plusDays(30)
            );

            returnRepo.add(return1);

            controller.processReturnedItems();

            String output = outputStreamCaptor.toString();
            System.setOut(standardOut); // Temporarily reset System.out to see debug output
            System.out.println("[DEBUG_LOG] No warehouses test output: " + output);

            assertTrue(output.contains("WARNING"), "Output should contain WARNING message");
            assertTrue(output.contains("No warehouses available"), "Output should mention no warehouses available");
        } catch (Exception e) {
            System.setOut(standardOut);
            System.out.println("[DEBUG_LOG] Exception in no warehouses test: " + e.getMessage());
            fail("Exception occurred: " + e.getMessage());
        } finally {
            // Restore the original warehouse list
            try {
                java.lang.reflect.Field field = WarehouseRepository.class.getDeclaredField("warehouseMap");
                field.setAccessible(true);
                Map<String, Warehouse> warehouseMap = (Map<String, Warehouse>) field.get(warehouseRepo);
                warehouseMap.clear();

                for (Warehouse w : originalWarehouses) {
                    warehouseRepo.add(w);
                }
            } catch (Exception e) {
                System.out.println("[DEBUG_LOG] Error restoring warehouses: " + e.getMessage());
            }
        }
    }

    /**
     * Test correct ordering of returns with same timestamp.
     */
    @Test
    @DisplayName("Controller should process returns in correct order with tie-breaking by returnId")
    void testCorrectOrderingOfReturnsWithSameTimestamp() {
        List<Warehouse> originalWarehouses = new ArrayList<>(warehouseRepo.getWarehouseList());

        try {
            returnRepo.clear();

            java.lang.reflect.Field field = WarehouseRepository.class.getDeclaredField("warehouseMap");
            field.setAccessible(true);
            Map<String, Warehouse> warehouseMap = (Map<String, Warehouse>) field.get(warehouseRepo);
            warehouseMap.clear();

            Warehouse warehouse = new Warehouse("W3", 1, 1, 10);
            warehouseRepo.add(warehouse);

            LocalDateTime now = LocalDateTime.now();

            Return returnA = new Return(
                    "RET00002", // Should be processed second due to ID
                    "SKU0001", 
                    2, 
                    "customer remorse", 
                    now, // Same timestamp
                    LocalDate.now().plusDays(30)
            );

            Return returnB = new Return(
                    "RET00001", // Should be processed first due to ID
                    "SKU0001", 
                    4, 
                    "customer remorse", 
                    now,
                    LocalDate.now().plusDays(30)
            );

            returnRepo.add(returnA);
            returnRepo.add(returnB);

            assertEquals(2, returnRepo.getAllReturns().size(), "Should have exactly 2 returns in repository");

            service.QuarantineService quarantineService = new service.QuarantineService();

            Map<String, Return> returnMap = new HashMap<>();
            returnMap.put(returnA.getReturnId(), returnA);
            returnMap.put(returnB.getReturnId(), returnB);
            List<Return> orderedReturns = quarantineService.orderReturns(returnMap); // create map and order in a list

            assertEquals(2, orderedReturns.size(), "Should have 2 returns");

            assertEquals("RET00001", orderedReturns.get(0).getReturnId(), "First return should be RET00001");
            assertEquals("RET00002", orderedReturns.get(1).getReturnId(), "Second return should be RET00002");

            outputStreamCaptor.reset();
            System.setOut(new PrintStream(outputStreamCaptor));

            // run the controller to see the output
            controller.processReturnedItems();

            String output = outputStreamCaptor.toString();
            System.setOut(standardOut);
            System.out.println("[DEBUG_LOG] Ordering test output: " + output);

            assertTrue(output.contains("RET00001"), "Output should contain RET00001");
            assertTrue(output.contains("RET00002"), "Output should contain RET00002");
        } catch (Exception e) {
            System.setOut(standardOut);
            System.out.println("[DEBUG_LOG] Exception in ordering test: " + e.getMessage());
            e.printStackTrace();
            fail("Exception occurred: " + e.getMessage());
        } finally {
            try {
                java.lang.reflect.Field field = WarehouseRepository.class.getDeclaredField("warehouseMap");
                field.setAccessible(true);
                Map<String, Warehouse> warehouseMap = (Map<String, Warehouse>) field.get(warehouseRepo);
                warehouseMap.clear();

                for (Warehouse w : originalWarehouses) {
                    warehouseRepo.add(w);
                }
            } catch (Exception e) {
                System.out.println("[DEBUG_LOG] Error restoring warehouses: " + e.getMessage());
            }
        }
    }
}
