package warehouseManagement.model;

import model.*;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FFPackerTest {

    @Test
    void testPackingInATrolley() {
        // Arrange
        List<AllocationRow> allocationRows = new ArrayList<>();

        Item item = new Item("SKU123", "Product A", "Category", "unit", 1.0, 2.0);
        Box box = new Box();
        box.setBoxID("BOX1");
        box.setContent(item);
        box.setCoordinate(new Coordinate(1, 1,1));

        AllocationRow row = new AllocationRow("ORDER1", 1, box, 3);
        allocationRows.add(row);

        Order order = new Order("ORDER1", LocalDateTime.now(), 1);
        int trolleyWeight = 10;

        // Act
        FFPacker.pack(allocationRows, trolleyWeight, order);

        // Assert
        assertDoesNotThrow(() -> FFPacker.pack(allocationRows, trolleyWeight, order));
    }

    @Test
    void testItemHeavierThanTrolley() {
        List<AllocationRow> allocationRows = new ArrayList<>();

        Item item = new Item("SKU999", "Heavy Item", "Category", "unit", 1.0, 15.0);
        Box box = new Box();
        box.setBoxID("BOX_HEAVY");
        box.setContent(item);
        box.setCoordinate(new Coordinate(1, 1,1));

        AllocationRow row = new AllocationRow("ORDER2", 1, box, 1);
        allocationRows.add(row);

        Order order = new Order("ORDER2", LocalDateTime.now(), 1);
        int trolleyWeight = 10; // too small

        assertThrows(IllegalArgumentException.class, () -> FFPacker.pack(allocationRows, trolleyWeight, order));
    }

    @Test
    void testBoxesDivideBetweenTrolleys() {
        List<AllocationRow> allocationRows = new ArrayList<>();

        Item item = new Item("SKU456", "Medium Item", "Category", "unit", 1.0, 4.0);
        Box box = new Box();
        box.setBoxID("BOX2");
        box.setContent(item);
        box.setCoordinate(new Coordinate(2, 2,2));

        AllocationRow row = new AllocationRow("ORDER3", 1, box, 5);
        allocationRows.add(row);

        Order order = new Order("ORDER3", LocalDateTime.now(), 1);
        int trolleyWeight = 10;

        assertDoesNotThrow(() -> FFPacker.pack(allocationRows, trolleyWeight, order));
    }

    @Test
    void testEmptyAllocationList() {
        List<AllocationRow> allocationRows = new ArrayList<>();
        Order order = new Order("ORDER4", LocalDateTime.now(), 1);
        int trolleyWeight = 10;

        assertDoesNotThrow(() -> FFPacker.pack(allocationRows, trolleyWeight, order));
    }

    @Test
    void testExactFitInTrolley() {
        List<AllocationRow> allocationRows = new ArrayList<>();

        Item item = new Item("SKU789", "Exact Fit Item", "Category", "unit", 1.0, 2.5);
        Box box = new Box();
        box.setBoxID("BOX3");
        box.setContent(item);
        box.setCoordinate(new Coordinate(3, 3,3));

        AllocationRow row = new AllocationRow("ORDER5", 1, box, 4);
        allocationRows.add(row);

        Order order = new Order("ORDER5", LocalDateTime.now(), 1);
        int trolleyWeight = 10;

        assertDoesNotThrow(() -> FFPacker.pack(allocationRows, trolleyWeight, order));
    }

}