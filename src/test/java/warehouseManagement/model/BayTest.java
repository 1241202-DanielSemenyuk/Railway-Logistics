package warehouseManagement.model;

import model.Bay;
import model.Box;
import model.Warehouse;
import model.Item;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import repository.ItemRepository;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class BayTest {

    private Warehouse wh;
    private Bay bay;

    @BeforeEach
    void setup() {
        wh = new Warehouse("W1", 1, 1, 10);
        bay = wh.getBays().getFirst();
        ItemRepository.getInstance().add(new Item("SKU_BAY", "ItemBay", "Cat", "u", 1, 1));
    }

    @Test
    void loadBoxSetsCoordinateAndReducesCapacity() {
        Box box = new Box("BOX_B1", "SKU_BAY", 3, LocalDateTime.now());

        int beforeCapacity = bay.getCurrentCapacity();
        bay.loadBox(box);

        assertEquals(beforeCapacity - 1, bay.getCurrentCapacity());
        assertEquals(bay.getCoordinates(), box.getCoordinate());
        assertNotSame(bay.getCoordinates(), box.getCoordinate());
    }

    @Test
    void deleteBoxRemovesOnlyIfPresent() {
        Box b1 = new Box("BOX_B2", "SKU_BAY", 2, LocalDateTime.now());
        Box b2 = new Box("BOX_B3", "SKU_BAY", 4, LocalDateTime.now());

        int capBefore = bay.getCurrentCapacity();
        bay.loadBox(b1);
        // deleting a box not present should do nothing to capacity
        bay.deleteBox(b2);
        assertEquals(capBefore - 1, bay.getCurrentCapacity());

        // deleting the existing box should increase capacity by 1
        bay.deleteBox(b1);
        assertEquals(capBefore, bay.getCurrentCapacity());
    }

    @Test
    void toStringContainsCapacityAndCoordinates() {
        String s = bay.toString();
        String coordPart = "Bay (" + bay.getCoordinates().getAisleNum() + "," + bay.getCoordinates().getBayNum() + ")";
        String capPart = "[Capacity: " + bay.getCurrentCapacity() + "/" + bay.getCapacityBoxes() + "]";
        assertTrue(s.contains(coordPart));
        assertTrue(s.contains(capPart));
        assertTrue(s.contains("Coordinates:"));
    }

    @Test
    void moveBoxes_reducesFirstCapacity_and_loadBoxes_setsCoordinates_and_capacity() {

        wh = new Warehouse("W1", 1, 1, 10);
        wh.addBay(1, 2, 10);
        Bay bay1 = wh.getBays().get(0);
        Bay bay2 = wh.getBays().get(1);
        ItemRepository.getInstance().add(new Item("SKU_MOVE", "ItemMove", "Cat", "u", 1, 1));

        Box b1 = new Box("MB1", "SKU_MOVE", 1, LocalDateTime.now());
        Box b2 = new Box("MB2", "SKU_MOVE", 1, LocalDateTime.now());
        Box b3 = new Box("MB3", "SKU_MOVE", 1, LocalDateTime.now());

        int cap1Before = bay1.getCurrentCapacity();
        bay1.loadBox(b1);
        bay1.loadBox(b2);
        bay1.loadBox(b3);
        assertEquals(cap1Before - 3, bay1.getCurrentCapacity());

        // Move two boxes out
        List<Box> moved = bay1.moveBoxes(2);
        // capacity should increase by 2
        assertEquals(cap1Before - 1, bay1.getCurrentCapacity());
        assertEquals(2, moved.size());

        int cap2Before = bay2.getCurrentCapacity();
        bay2.loadBoxes(moved);
        // capacity of bay2 should drop by 2
        assertEquals(cap2Before - 2, bay2.getCurrentCapacity());
        // moved boxes have coordinates of bay2 now
        for (Box b : moved) {
            assertEquals(bay2.getCoordinates(), b.getCoordinate());
        }
    }
}
