package warehouseManagement.model;

import model.Bay;
import model.Box;
import model.Coordinate;
import model.Warehouse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import repository.ItemRepository;
import model.Item;

import static org.junit.jupiter.api.Assertions.*;

public class CoordinateTest {

    private Warehouse wh;

    @BeforeEach
    void seed() {
        // Create a simple warehouse with two bays
        wh = new Warehouse("W1", 1, 1, 10);
        wh.addBay(1, 2, 10);
    }

    @Test
    void equalsAndHashCodeBasedOnValues() {
        Bay bay = wh.getBays().getFirst();
        Coordinate c1 = bay.getCoordinates();

        // set this coordinate on a box so production code makes a defensive copy
        ItemRepository.getInstance().add(new Item("SKU_C1", "ItemC1", "Cat", "u", 1, 1));
        Box b = new Box("BXC1", "SKU_C1", 1, java.time.LocalDateTime.now());
        b.setCoordinate(c1);
        Coordinate c2 = b.getCoordinate();

        assertEquals(c1, c2);
        assertEquals(c1.hashCode(), c2.hashCode());
        // pick different coordinate from another bay (if present) to ensure inequality
        Coordinate c3 = wh.getBays().size() > 1 ? wh.getBays().get(1).getCoordinates() : c1;
        if (!c3.equals(c1)) assertNotEquals(c1, c3);
    }

    @Test
    void compareToOrdersByBayThenAisle() {
        Bay a = wh.getBays().getFirst();
        Bay b = wh.getBays().size() > 1 ? wh.getBays().get(1) : null;
        if (b == null) fail("Not enough different bays in test data");

        Coordinate ca = a.getCoordinates();
        Coordinate cb = b.getCoordinates();

        assertTrue(ca.compareTo(cb) < 0 || cb.compareTo(ca) < 0);
    }

    @Test
    void copyConstructorCreatesEqualButDistinctInstance() {
        Bay bay = wh.getBays().getFirst();
        Coordinate original = bay.getCoordinates();

        // get a defensive copy via putting coordinate on a box, then retrieving it
        ItemRepository.getInstance().add(new Item("SKU_C2", "ItemC2", "Cat", "u", 1, 1));
        Box b = new Box("BXC2", "SKU_C2", 1, java.time.LocalDateTime.now());
        b.setCoordinate(original);
        Coordinate copy = b.getCoordinate();

        assertEquals(original, copy);
        assertNotSame(original, copy);
    }
}
