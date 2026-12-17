package warehouseManagement.model;

import model.ReturnStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The type Return status test.
 */
class ReturnStatusTest {

    /**
     * Test enum values exist.
     */
    @Test
    @DisplayName("Enum should contain all expected constants")
    void testEnumValuesExist() {
        ReturnStatus[] statuses = ReturnStatus.values();

        assertAll(
                () -> assertTrue(contains(statuses, ReturnStatus.PENDING)),
                () -> assertTrue(contains(statuses, ReturnStatus.USABLE)),
                () -> assertTrue(contains(statuses, ReturnStatus.UNUSABLE))
        );
    }

    /**
     * Test value of.
     */
    @Test
    @DisplayName("valueOf() should correctly return enum constants by name")
    void testValueOf() {
        assertEquals(ReturnStatus.PENDING, ReturnStatus.valueOf("PENDING"));
        assertEquals(ReturnStatus.USABLE, ReturnStatus.valueOf("USABLE"));
        assertEquals(ReturnStatus.UNUSABLE, ReturnStatus.valueOf("UNUSABLE"));
    }

    /**
     * Test value of invalid.
     */
    @Test
    @DisplayName("valueOf() throws IllegalArgumentException for invalid name")
    void testValueOfInvalid() {
        assertThrows(IllegalArgumentException.class, () -> ReturnStatus.valueOf("INVALID_STATUS"));
    }

    private boolean contains(ReturnStatus[] array, ReturnStatus value) {
        for (ReturnStatus s : array) {
            if (s == value) return true;
        }
        return false;
    }
}

