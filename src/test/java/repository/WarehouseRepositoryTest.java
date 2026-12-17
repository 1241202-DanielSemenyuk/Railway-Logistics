package repository;

import model.Warehouse;
import model.Wagon;
import org.junit.jupiter.api.*;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class WarehouseRepositoryTest {

    private WarehouseRepository repo;

    @BeforeEach
    void setUp() {
        try {
            var field = WarehouseRepository.class.getDeclaredField("instance");
            field.setAccessible(true);
            field.set(null, null);
        } catch (Exception ignored) {}

        repo = WarehouseRepository.getInstance();
    }

    @Test
    void testSingletonIsConsistent() {
        assertSame(repo, WarehouseRepository.getInstance());
    }

    @Test
    void testAddWarehouseStoresIt() {
        Warehouse w = new Warehouse("W1", 1, 1, 10);
        repo.add(w);
        assertEquals(1, repo.getWarehousesIDs().size());
        assertEquals(w, repo.getWarehouse("W1"));
    }

    @Test
    void testCreateNewWarehouseWhenNotExists() {
        String[] parts = {"W2", "1", "1", "5"};
        Warehouse w = repo.create(parts);
        assertNotNull(w);
        assertEquals("W2", w.getWarehouseID());
    }

    @Test
    void testCreateAddsBayWhenWarehouseAlreadyExists() {
        Warehouse w = new Warehouse("W3", 1, 1, 10);
        repo.add(w);
        int before = w.getBays().size();
        Warehouse newBay = new Warehouse("W3", 2, 2, 15);
        Warehouse updated = repo.add(newBay);
        int after = updated.getBays().size();
        assertTrue(after > before, "Should have added a new bay to existing warehouse");
    }

    @Test
    void testAddStringArrayDelegatesToCreate() {
        String[] parts = {"W4", "3", "3", "20"};
        Warehouse w = repo.add(parts);
        assertEquals("W4", w.getWarehouseID());
    }

    @Test
    void testListPrintsWarehouses() {
        Warehouse w = new Warehouse("W5", 1, 1, 5);
        repo.add(w);
        assertDoesNotThrow(repo::list, "list() should print without throwing exceptions");
    }

    @Test
    void testGetWarehousesIDsReturnsCopy() {
        Warehouse w = new Warehouse("W6", 1, 1, 5);
        repo.add(w);
        List<String> ids = repo.getWarehousesIDs();
        ids.clear(); // modify copy
        assertFalse(repo.getWarehousesIDs().isEmpty(), "Must return a copy, not internal reference");
    }

    @Test
    void testUnloadWagonsIteratesOverWarehouses() {
        Warehouse w1 = new Warehouse("W7", 1, 1, 2);
        Warehouse w2 = new Warehouse("W8", 2, 1, 2);
        repo.add(w1);
        repo.add(w2);

        Wagon dummy = new Wagon("WGN-1");
        List<Wagon> wagons = new ArrayList<>();
        wagons.add(dummy);

        assertDoesNotThrow(() -> repo.unloadWagons(wagons),
                "Should iterate and call unloadWagon safely for each warehouse");
    }

    @Test
    void testGetWarehouseReturnsNullWhenAbsent() {
        assertNull(repo.getWarehouse("Unknown"));
    }


}

