package warehouseManagement.model;

import model.*;
import org.junit.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertThrows;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

public class BFDPackerTest {

    //Checks if the BFD packing algorithm chooses the best trolley for items based on weight
    @Test
    public void testBFDPacking() {
        List<AllocationRow> allocationRows = new ArrayList<>();

        Item item1 = new Item("SKU1", "Light Item", "Cat", "unit", 1.0, 2.0);
        Item item2 = new Item("SKU2", "Heavy Item", "Cat", "unit", 1.0, 5.0);

        Box box1 = new Box(); box1.setBoxID("BOX1"); box1.setContent(item1); box1.setCoordinate(new Coordinate(1, 1,1));
        Box box2 = new Box(); box2.setBoxID("BOX2"); box2.setContent(item2); box2.setCoordinate(new Coordinate(1, 2,1));

        allocationRows.add(new AllocationRow("ORDER8", 1, box1, 2));
        allocationRows.add(new AllocationRow("ORDER8", 2, box2, 1));

        Order order = new Order("ORDER8", LocalDateTime.now(), 1);
        int trolleyWeight = 10;

        assertDoesNotThrow(() -> BFDPacker.pack(allocationRows, trolleyWeight, order));
    }

    @Test
    public void testTooHeavyBox() {
        List<AllocationRow> allocationRows = new ArrayList<>();

        Item item = new Item("SKU_HEAVY", "Too Heavy", "Cat", "unit", 1.0, 20.0); // 20kg
        Box box = new Box(); box.setBoxID("BOX_HEAVY"); box.setContent(item); box.setCoordinate(new Coordinate(2, 2,1));

        allocationRows.add(new AllocationRow("ORDER9", 1, box, 1)); // 20kg

        Order order = new Order("ORDER9", LocalDateTime.now(), 1);
        int trolleyWeight = 10;

        assertThrows(IllegalArgumentException.class, () -> BFDPacker.pack(allocationRows, trolleyWeight, order));
    }

    @Test
    public void testEmptyAllocationList() {
        List<AllocationRow> allocationRows = new ArrayList<>();
        Order order = new Order("ORDER10", LocalDateTime.now(), 1);
        int trolleyWeight = 10;

        assertDoesNotThrow(() -> BFDPacker.pack(allocationRows, trolleyWeight, order));
    }

    @Test
    public void testExactFit() {
        List<AllocationRow> allocationRows = new ArrayList<>();

        Item item = new Item("SKU_EXACT", "Exact Fit", "Cat", "unit", 1.0, 2.5); // 2.5kg
        Box box = new Box(); box.setBoxID("BOX_EXACT"); box.setContent(item); box.setCoordinate(new Coordinate(3, 3,4));

        allocationRows.add(new AllocationRow("ORDER11", 1, box, 4)); // 10kg

        Order order = new Order("ORDER11", LocalDateTime.now(), 1);
        int trolleyWeight = 10;

        assertDoesNotThrow(() -> BFDPacker.pack(allocationRows, trolleyWeight, order));
    }

}
