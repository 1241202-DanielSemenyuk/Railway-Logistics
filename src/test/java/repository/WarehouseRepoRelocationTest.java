package repository;

import model.Bay;
import model.Box;
import model.Warehouse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WarehouseRepoRelocationTest {

    private WarehouseRepository repo;

    @BeforeEach
    void resetSingleton() {
        try {
            var field = WarehouseRepository.class.getDeclaredField("instance");
            field.setAccessible(true);
            field.set(null, null);
        } catch (Exception ignored) {}
        repo = WarehouseRepository.getInstance();
    }

    private static Box newBox(String id) {
        return new Box(id, "SKU_TEST", 1, LocalDateTime.now());
    }

    @Test
    void relocate_moves_boxes_into_first_free_bay_in_order_single_warehouse() {
        // Warehouse with 2 bays: A(aisle=1,bay=1, cap=2 empty), B(aisle=1,bay=2, cap=5 with 2 boxes)
        Warehouse w = new Warehouse("W1", 1, 1, 2); // A
        w.addBay(1, 2, 5); // B
        repo.add(w);

        List<Bay> bays = w.getBays();
        Bay bayA = bays.get(0);
        Bay bayB = bays.get(1);

        Box b1 = newBox("BX-1");
        Box b2 = newBox("BX-2");
        bayB.loadBox(b1);
        bayB.loadBox(b2);

        assertEquals(2, bayA.getCurrentCapacity());
        assertEquals(3, bayB.getCurrentCapacity());

        repo.relocateStock();

        // After relocation, A should be full, B should have moved its boxes
        assertEquals(0, bayA.getCurrentCapacity(), "Bay A should be full after relocation");
        assertEquals(5, bayB.getCapacityBoxes());
        assertEquals(5, bayB.getCurrentCapacity(), "Bay B should be empty after relocation");
        assertTrue(bayB.getBoxes().isEmpty(), "Bay B must have no boxes left");
        assertEquals(2, bayA.getBoxes().size(), "Bay A must contain the moved boxes");

        // Coordinates of boxes must be updated to Bay A's coordinate
        bayA.getBoxes().forEach(box -> assertEquals(bayA.getCoordinates(), box.getCoordinate()));
    }

    @Test
    void relocate_cascades_across_multiple_bays_filling_earliest_first() {
        // Three bays ordered by coordinates: A(cap=2 empty), B(cap=2 with 1), C(cap=2 with 1)
        Warehouse w = new Warehouse("W2", 1, 1, 2); // A
        w.addBay(1, 2, 2); // B
        w.addBay(1, 3, 2); // C
        repo.add(w);

        List<Bay> bays = w.getBays();
        Bay bayA = bays.get(0);
        Bay bayB = bays.get(1);
        Bay bayC = bays.get(2);

        bayB.loadBox(newBox("BX-B1"));
        bayC.loadBox(newBox("BX-C1"));

        assertEquals(2, bayA.getCurrentCapacity());
        assertEquals(1, bayB.getCurrentCapacity());
        assertEquals(1, bayC.getCurrentCapacity());

        repo.relocateStock();

        // Expect A to be full (2 boxes), B and C empty
        assertEquals(0, bayA.getCurrentCapacity());
        assertEquals(2, bayA.getBoxes().size());
        assertEquals(2, bayB.getCapacityBoxes());
        assertEquals(2, bayB.getCurrentCapacity());
        assertTrue(bayB.getBoxes().isEmpty());
        assertEquals(2, bayC.getCapacityBoxes());
        assertEquals(2, bayC.getCurrentCapacity());
        assertTrue(bayC.getBoxes().isEmpty());

        // All boxes now in A and coordinates updated accordingly
        bayA.getBoxes().forEach(box -> assertEquals(bayA.getCoordinates(), box.getCoordinate()));
    }

    @Test
    void relocate_noop_when_no_earlier_free_bay_available() {
        // A is full, B has 1 free slot and 1 box; there is no earlier free bay before B
        Warehouse w = new Warehouse("W3", 1, 1, 1); // A cap=1
        w.addBay(1, 2, 2); // B cap=2
        repo.add(w);

        List<Bay> bays = w.getBays();
        Bay bayA = bays.get(0);
        Bay bayB = bays.get(1);

        // Fill A
        bayA.loadBox(newBox("BX-A1"));
        // Put 1 box in B (so B has free capacity but no earlier free bay exists)
        Box bx = newBox("BX-B1");
        bayB.loadBox(bx);

        int aCapBefore = bayA.getCurrentCapacity();
        int bCapBefore = bayB.getCurrentCapacity();
        int bSizeBefore = bayB.getBoxes().size();

        repo.relocateStock();

        // State should remain unchanged
        assertEquals(aCapBefore, bayA.getCurrentCapacity());
        assertEquals(bCapBefore, bayB.getCurrentCapacity());
        assertEquals(bSizeBefore, bayB.getBoxes().size());
        assertEquals(bayB.getCoordinates(), bx.getCoordinate(), "Box should remain in bay B");
    }
}
