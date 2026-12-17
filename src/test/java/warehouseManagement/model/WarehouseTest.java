package warehouseManagement.model;

import model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import repository.ItemRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class WarehouseTest {

    private Warehouse wh;
    private List<Wagon> wagons;

    @BeforeEach
    void seed() {
        // Create items used by Boxes (Box constructor looks up Item in ItemRepository)
        ItemRepository itemRepo = ItemRepository.getInstance();
        itemRepo.add(new Item("SKU0005", "Item5", "Cat", "pcs", 1.0, 1.0));
        itemRepo.add(new Item("SKU0006", "Item6", "Cat", "pcs", 1.0, 1.0));
        itemRepo.add(new Item("SKU0017", "Item17", "Cat", "pcs", 1.0, 1.0));
        itemRepo.add(new Item("SKU0022", "Item22", "Cat", "pcs", 1.0, 1.0));

        // Create wagons with boxes (made-up data)
        wagons = new ArrayList<>();

        Wagon w1 = new Wagon("WGN001");
        w1.add(new Box("BOX00001", "SKU0022", 5, LocalDateTime.now().minusDays(3)));
        wagons.add(w1);

        Wagon w2 = new Wagon("WGN002");
        w2.add(new Box("BOX00081", "SKU0005", 46, LocalDateTime.now().minusDays(10)));
        w2.add(new Box("BOX00082", "SKU0005", 20, LocalDateTime.now().minusDays(5)));
        w2.add(new Box("BOX00083", "SKU0005", 10, LocalDateTime.now().minusDays(1)));
        wagons.add(w2);

        Wagon w3 = new Wagon("WGN003");
        w3.add(new Box("BOX000A", "SKU0006", 30, LocalDateTime.now().minusDays(8), LocalDate.now().plusDays(5)));
        w3.add(new Box("BOX000B", "SKU0006", 12, LocalDateTime.now().minusDays(2)));
        wagons.add(w3);

        Wagon w4 = new Wagon("WGN004");
        w4.add(new Box("BOX001A", "SKU0017", 15, LocalDateTime.now().minusDays(6)));
        w4.add(new Box("BOX001B", "SKU0017", 7, LocalDateTime.now().minusDays(2)));
        wagons.add(w4);

        // Prepare a test warehouse W1 with multiple bays
        wh = new Warehouse("W1", 1, 1, 10); // initial bay
        for (int b = 2; b <= 5; b++) {
            wh.addBay(1, b, 10);
        }
    }

    @Test
    void requestGreaterThanFirstFullyConsumes_firstBoxesDeleted() {
        // Unload all boxes from our made-up wagons into the test warehouse
        List<Box> allBoxes = new LinkedList<>();
        for (Wagon wagon : wagons) allBoxes.addAll(wagon.unloadBoxes());
        Collections.sort(allBoxes);
        wh.unloadBoxes(allBoxes);

        // Use boxes for SKU0006 (made-up data ensures at least two)
        List<Box> boxes = findBoxesForSku(wh, "SKU0006");
        assertTrue(boxes.size() >= 2, "Need at least two boxes for this test");

        Box first = boxes.get(0);
        Box second = boxes.get(1);
        int beforeFirst = first.getQuantity();
        int beforeSecond = second.getQuantity();

        int request = beforeFirst + beforeSecond;

        Box third = boxes.size() > 2 ? boxes.get(2) : null;
        Integer beforeThird = third != null ? third.getQuantity() : null;

        wh.dispatchItem("SKU0006", request);

        assertNull(findBoxInWarehouse(wh, first.getBoxID()),
                "First fully-used box should be removed");
        assertNull(findBoxInWarehouse(wh, second.getBoxID()),
                "Second fully-used box should be removed");

        if (third != null) {
            Box thirdAfter = findBoxInWarehouse(wh, third.getBoxID());
            assertNotNull(thirdAfter, "Third box should still exist");
            assertEquals(beforeThird.intValue(), thirdAfter.getQuantity(),
                    "Third box should be untouched");
        }
    }

    @Test
    void unloadContinuesToNextWarehouse_whenFirstGetsFull() {
        // Gather all boxes from our wagons
        List<Box> allBoxes = new LinkedList<>();
        for (Wagon wagon : wagons) {
            allBoxes.addAll(wagon.unloadBoxes());
        }
        assertFalse(allBoxes.isEmpty(), "There should be boxes from wagons to run the test");

        // First tiny warehouse (very small capacity to force leftovers)
        Warehouse first = new Warehouse("W1", 1, 1, 1);
        // Second warehouse with larger capacity to accept the leftovers
        Warehouse second = new Warehouse("W2", 1, 2, 200);

        List<Box> leftoversAfterFirst = first.unloadBoxes(new LinkedList<>(allBoxes));
        List<Box> leftoversAfterSecond = second.unloadBoxes(new LinkedList<>(leftoversAfterFirst));

        assertTrue(leftoversAfterSecond.isEmpty(), "Second warehouse should accept leftovers from the first warehouse");
        boolean secondHasBoxes = second.getBays().stream().anyMatch(b -> !b.getBoxes().isEmpty());
        assertTrue(secondHasBoxes, "Second warehouse should have received boxes");
    }

    @Test
    void unloadMaintainsFEFOAcrossWarehouses() {
        // Gather and sort all boxes
        List<Box> allBoxes = new LinkedList<>();
        for (Wagon wagon : wagons) {
            allBoxes.addAll(wagon.unloadBoxes());
        }
        Collections.sort(allBoxes);
        assertFalse(allBoxes.isEmpty(), "There should be boxes available");

        Warehouse wA = new Warehouse("W1", 1, 1, 2);
        Warehouse wB = new Warehouse("W2", 1, 2, 500);

        List<Box> remAfterA = wA.unloadBoxes(new LinkedList<>(allBoxes));
        List<Box> remAfterB = wB.unloadBoxes(new LinkedList<>(remAfterA));

        String sku = "SKU0005";
        List<Box> combined = new ArrayList<>();
        combined.addAll(findBoxesForSku(wA, sku));
        combined.addAll(findBoxesForSku(wB, sku));

        assertTrue(combined.size() >= 2, "Need at least two boxes across warehouses for the SKU to verify ordering");

        List<Box> sorted = new ArrayList<>(combined);
        Collections.sort(sorted);

        assertEquals(sorted, combined, "FEFO/FIFO ordering should be preserved across warehouses when unloading sequentially");
    }

    @Test
    void boxesPlaced_inFEFO_thenFIFO_order() {
        // gather boxes from wagons and unload into the test warehouse
        List<Box> allBoxes = new LinkedList<>();
        for (Wagon wagon : wagons) {
            allBoxes.addAll(wagon.unloadBoxes());
        }
        Collections.sort(allBoxes);
        wh.unloadBoxes(allBoxes);

        String sku = "SKU0005";
        List<Box> boxes = findBoxesForSku(wh, sku);
        assertTrue(boxes.size() >= 2, "Test requires at least two boxes for the SKU to verify ordering");

        List<Box> sorted = new ArrayList<>(boxes);
        Collections.sort(sorted);

        assertEquals(sorted, boxes, "Boxes for the SKU should be placed in FEFO then FIFO order");
    }

    @Test
    void warehousesFull_printsLeftoverWarning() {
        // Create a tiny warehouse
        Warehouse tiny = new Warehouse("W1", 1, 1, 1);

        // Gather all boxes from wagons
        List<Box> allBoxes = new LinkedList<>();
        for (Wagon wagon : wagons) {
            allBoxes.addAll(wagon.unloadBoxes());
        }

        List<Box> remaining = tiny.unloadBoxes(allBoxes);
        assertFalse(remaining.isEmpty(), "Tiny warehouse should not be able to unload all boxes; leftovers expected");
    }

    @Test
    void unloadWagonFillsBaysAndAssignsCoordinates() {
        // Find the specific wagon and box we created in seed
        Wagon sampleWagon = null;
        for (Wagon w : wagons) if ("WGN001".equals(w.getWagonId())) sampleWagon = w;
        assertNotNull(sampleWagon, "WGN001 should exist");

        Box sampleBox = sampleWagon.getBoxByID("BOX00001");
        assertNotNull(sampleBox, "BOX00001 should exist in WGN001 before unloading");
        assertNull(sampleBox.getCoordinate(), "Box should have no coordinate before unloading");

        int initialTotalCapacity = wh.getBays().stream().mapToInt(Bay::getCurrentCapacity).sum();
        assertTrue(initialTotalCapacity > 0);

        // unload all wagons into the warehouse
        List<Box> allBoxes = new LinkedList<>();
        for (Wagon wagon : wagons) allBoxes.addAll(wagon.unloadBoxes());
        Collections.sort(allBoxes);
        wh.unloadBoxes(allBoxes);

        assertNotNull(sampleBox.getCoordinate(), "Box should have been assigned a coordinate after unloading");
        Set<Coordinate> bayCoords = new HashSet<>();
        for (Bay b : wh.getBays()) bayCoords.add(b.getCoordinates());
        assertTrue(bayCoords.contains(sampleBox.getCoordinate()), "Assigned coordinate should match some bay coordinate");

        int afterTotalCapacity = wh.getBays().stream().mapToInt(Bay::getCurrentCapacity).sum();
        assertTrue(afterTotalCapacity < initialTotalCapacity, "Total capacity should decrease after unloading");
    }

    @Test
    void firstBoxHandlesRequest_decrementsOnlyFirstBox() {
        // unload wagons into warehouse
        List<Box> allBoxes = new LinkedList<>();
        for (Wagon wagon : wagons) allBoxes.addAll(wagon.unloadBoxes());
        Collections.sort(allBoxes);
        wh.unloadBoxes(allBoxes);

        List<Box> boxes = findBoxesForSku(wh, "SKU0017");
        assertFalse(boxes.isEmpty(), "There must be at least one box for SKU0017");

        Box first = boxes.get(0);
        assertNotNull(first);
        int beforeFirst = first.getQuantity();
        assertTrue(beforeFirst > 1, "First box must have more than 1 unit");

        Map<String, Integer> otherBefore = new HashMap<>();
        for (int i = 1; i < boxes.size(); i++) {
            Box b = boxes.get(i);
            otherBefore.put(b.getBoxID(), b.getQuantity());
        }

        int request = beforeFirst - 1;
        wh.dispatchItem("SKU0017", request);

        Box firstAfter = findBoxInWarehouse(wh, first.getBoxID());
        assertNotNull(firstAfter, "First box should still exist");
        assertEquals(beforeFirst - request, firstAfter.getQuantity(),
                "First box quantity should be decremented");

        for (Map.Entry<String, Integer> e : otherBefore.entrySet()) {
            Box after = findBoxInWarehouse(wh, e.getKey());
            assertNotNull(after, "Other box should still exist");
            assertEquals(e.getValue(), after.getQuantity(),
                    "Other boxes should remain unchanged");
        }
    }

    @Test
    void exactConsumption_removesBox() {
        // unload wagons into warehouse
        List<Box> allBoxes = new LinkedList<>();
        for (Wagon wagon : wagons) allBoxes.addAll(wagon.unloadBoxes());
        Collections.sort(allBoxes);
        wh.unloadBoxes(allBoxes);

        Box target = findBoxInWarehouse(wh, "BOX00081"); // we created this in seed
        assertNotNull(target);

        int request = target.getQuantity();

        wh.dispatchItem("SKU0005", request);

        assertNull(findBoxInWarehouse(wh, "BOX00081"),
                "Box should be removed after exact consumption");
    }


    // Helper functions used by the tests
    private List<Box> findBoxesForSku(Warehouse wh, String sku) {
        List<Box> result = new ArrayList<>();
        for (Bay b : wh.getBays()) {
            for (Box box : b.getBoxes()) {
                if (sku.equals(box.getContent().getSku())) {
                    result.add(box);
                }
            }
        }
        return result;
    }

    private Box findBoxInWarehouse(Warehouse wh, String boxId) {
        for (Bay b : wh.getBays()) {
            for (Box box : b.getBoxes()) {
                if (boxId.equals(box.getBoxID())) {
                    return box;
                }
            }
        }
        return null;
    }

}
