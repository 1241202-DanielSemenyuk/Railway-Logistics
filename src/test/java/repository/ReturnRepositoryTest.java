package repository;

import model.Return;
import model.ReturnStatus;
import org.junit.jupiter.api.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The type Return repository test.
 */
class ReturnRepositoryTest {

    private ReturnRepository repo;

    /**
     * Sets up.
     */
    @BeforeEach
    void setUp() {
        // Reset singleton state via reflection for isolation between tests
        try {
            var instanceField = ReturnRepository.class.getDeclaredField("instance");
            instanceField.setAccessible(true);
            instanceField.set(null, null);
        } catch (Exception ignored) {}

        repo = ReturnRepository.getInstance();
    }

    /**
     * Test singleton returns same instance.
     */
    @Test
    void testSingletonReturnsSameInstance() {
        ReturnRepository repo2 = ReturnRepository.getInstance();
        assertSame(repo, repo2, "Should always return the same singleton instance");
    }

    /**
     * Test add new return stores it.
     */
    @Test
    void testAddNewReturnStoresIt() {
        Return r = new Return("R1", "SKU1", 5, "Defective",
                LocalDateTime.now(), LocalDate.now());
        repo.add(r);
        Map<String, Return> all = repo.getAllReturns();
        assertEquals(1, all.size());
        assertTrue(all.containsKey("R1"));
        assertEquals(r, all.get("R1"));
    }

    /**
     * Test add duplicate return does not overwrite.
     */
    @Test
    void testAddDuplicateReturnDoesNotOverwrite() {
        Return r1 = new Return("R1", "SKU1", 5, "Defective",
                LocalDateTime.now(), LocalDate.now());
        Return r2 = new Return("R1", "SKU2", 10, "Other",
                LocalDateTime.now(), null);
        repo.add(r1);
        repo.add(r2);
        Map<String, Return> all = repo.getAllReturns();
        assertEquals(1, all.size(), "Duplicate IDs should not overwrite existing entries");
        assertEquals("SKU1", all.get("R1").getSku());
    }

    /**
     * Test get return existing and non existing.
     */
    @Test
    void testGetReturnExistingAndNonExisting() {
        Return r = new Return("R1", "SKU1", 3, "Reason",
                LocalDateTime.now(), null);
        repo.add(r);
        assertNotNull(repo.getReturn("R1"));
        assertNull(repo.getReturn("XYZ"), "Unknown IDs should return null");
    }

    /**
     * Test add with string array creates return correctly.
     */
    @Test
    void testAddWithStringArrayCreatesReturnCorrectly() {
        String[] parts = {
                "R2", "SKU2", "7", "Broken",
                LocalDateTime.now().toString(),
                LocalDate.now().toString()
        };
        Return created = repo.add(parts);
        assertNotNull(created);
        assertEquals("R2", created.getReturnId());
        assertEquals("SKU2", created.getSku());
        assertEquals(7, created.getQty());
        assertEquals("Broken", created.getReason());
    }

    /**
     * Test create without expiry date.
     */
    @Test
    void testCreateWithoutExpiryDate() {
        String[] parts = {
                "R3", "SKU3", "2", "No expiry",
                LocalDateTime.now().toString()
        };
        Return r = repo.create(parts);
        assertNull(r.getExpiryDate(), "Expiry date should be null when missing from input");
    }

    /**
     * Test list prints all returns.
     */
    @Test
    void testListPrintsAllReturns() {
        Return r = new Return("R1", "SKU1", 5, "Defective",
                LocalDateTime.now(), LocalDate.now());
        repo.add(r);
        assertDoesNotThrow(repo::list, "Listing should not throw even with elements present");
    }

    /**
     * Test get all returns returns copy not reference.
     */
    @Test
    void testGetAllReturnsReturnsCopyNotReference() {
        Return r = new Return("R1", "SKU1", 5, "Defective",
                LocalDateTime.now(), LocalDate.now());
        repo.add(r);
        Map<String, Return> map1 = repo.getAllReturns();
        map1.clear(); // attempt to mutate
        Map<String, Return> map2 = repo.getAllReturns();
        assertFalse(map2.isEmpty(), "Internal map must be protected from external mutation");
    }
}
