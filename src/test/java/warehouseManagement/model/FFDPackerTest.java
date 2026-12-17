package warehouseManagement.model;

import model.*;
import org.junit.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

public class FFDPackerTest {

    @Test
    public void testSortByWeightDescending() {
        List<AllocationRow> allocationRows = new ArrayList<>();

        Item lightItem = new Item("SKU1", "Light", "Cat", "unit", 1.0, 1.0);
        Item heavyItem = new Item("SKU2", "Heavy", "Cat", "unit", 1.0, 5.0);

        Box box1 = new Box(); box1.setBoxID("BOX1"); box1.setContent(lightItem); box1.setCoordinate(new Coordinate(1, 1,0));
        Box box2 = new Box(); box2.setBoxID("BOX2"); box2.setContent(heavyItem); box2.setCoordinate(new Coordinate(1, 2,0));

        allocationRows.add(new AllocationRow("ORDER6", 1, box1, 2));
        allocationRows.add(new AllocationRow("ORDER6", 2, box2, 1));

        Order order = new Order("ORDER6", LocalDateTime.now(), 1);
        int trolleyWeight = 10;

        assertDoesNotThrow(() -> FFDPacker.pack(allocationRows, trolleyWeight, order));

        //Checks if the first item in the list is the heaviest one
        assertEquals(5.0, allocationRows.getFirst().getAllocatedWeight(), 0.001);
    }

    @Test
    public void testPackMultipleItems() {
        List<AllocationRow> allocationRows = new ArrayList<>();

        Item item1 = new Item("SKU1", "Item1", "Cat", "unit", 1.0, 3.0);
        Item item2 = new Item("SKU2", "Item2", "Cat", "unit", 1.0, 2.0);

        Box box1 = new Box(); box1.setBoxID("BOX1"); box1.setContent(item1); box1.setCoordinate(new Coordinate(1, 1,0));
        Box box2 = new Box(); box2.setBoxID("BOX2"); box2.setContent(item2); box2.setCoordinate(new Coordinate(1, 2,0));

        allocationRows.add(new AllocationRow("ORDER7", 1, box1, 2));
        allocationRows.add(new AllocationRow("ORDER7", 2, box2, 2));

        Order order = new Order("ORDER7", LocalDateTime.now(), 1);
        int trolleyWeight = 10;

        assertDoesNotThrow(() -> FFDPacker.pack(allocationRows, trolleyWeight, order));
    }

}
