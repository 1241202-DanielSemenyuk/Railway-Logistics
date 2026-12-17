package warehouseManagement.model;

import model.Return;
import model.ReturnStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The type Return test.
 */
class ReturnTest {

    private Return ret;
    private LocalDateTime date;
    private LocalDate expiry;

    /**
     * Sets up.
     */
    @BeforeEach
    void setUp() {
        date = LocalDateTime.of(2025, 10, 17, 12, 0);
        expiry = LocalDate.of(2025, 12, 31);
        ret = new Return("R001", "SKU123", 5, "Damaged", date, expiry);
    }

    /**
     * Test constructor initializes fields.
     */
    @Test
    @DisplayName("Constructor initializes all fields correctly")
    void testConstructorInitializesFields() {
        assertEquals("R001", ret.getReturnId());
        assertEquals("SKU123", ret.getSku());
        assertEquals(5, ret.getQty());
        assertEquals("Damaged", ret.getReason());
        assertEquals(date, ret.getDate());
        assertEquals(expiry, ret.getExpiryDate());
        assertEquals(ReturnStatus.PENDING, ret.getStatus());
    }

    /**
     * Test default constructor and setters.
     */
    @Test
    @DisplayName("Default constructor allows setting all properties later")
    void testDefaultConstructorAndSetters() {
        Return r = new Return();
        r.setReturnId("R002");
        r.setSku("SKU999");
        r.setQty(10);
        r.setReason("Expired");
        r.setDate(date);
        r.setExpiryDate(expiry);
        r.setStatus(ReturnStatus.UNUSABLE);

        assertAll(
                () -> assertEquals("R002", r.getReturnId()),
                () -> assertEquals("SKU999", r.getSku()),
                () -> assertEquals(10, r.getQty()),
                () -> assertEquals("Expired", r.getReason()),
                () -> assertEquals(date, r.getDate()),
                () -> assertEquals(expiry, r.getExpiryDate()),
                () -> assertEquals(ReturnStatus.UNUSABLE, r.getStatus())
        );
    }

    /**
     * Test flag as unusable.
     */
    @Test
    @DisplayName("flagAsUnusable() sets status=UNUSABLE")
    void testFlagAsUnusable() {
        ret.flagAsUnusable();
        assertEquals(ReturnStatus.UNUSABLE, ret.getStatus());
    }

    /**
     * Test flag as usable.
     */
    @Test
    @DisplayName("flagAsUsable() sets status=USABLE")
    void testFlagAsUsable() {
        ret.flagAsUsable();
        assertEquals(ReturnStatus.USABLE, ret.getStatus());
    }

    /**
     * Test to string contains all fields.
     */
    @Test
    @DisplayName("toString() should contain all key field values")
    void testToStringContainsAllFields() {
        String output = ret.toString();

        assertAll(
                () -> assertTrue(output.contains("R001")),
                () -> assertTrue(output.contains("SKU123")),
                () -> assertTrue(output.contains("Damaged")),
                () -> assertTrue(output.contains("qty=5")),
                () -> assertTrue(output.contains("status=PENDING"))
        );
    }

    /**
     * Test mutability.
     */
    @Test
    @DisplayName("Changing fields updates values correctly")
    void testMutability() {
        ret.setReturnId("NEWID");
        ret.setSku("NEWSKU");
        ret.setQty(99);
        ret.setReason("Test Reason");
        ret.setDate(LocalDateTime.of(2026, 1, 1, 0, 0));
        ret.setExpiryDate(LocalDate.of(2026, 6, 30));
        ret.setStatus(ReturnStatus.USABLE);

        assertAll(
                () -> assertEquals("NEWID", ret.getReturnId()),
                () -> assertEquals("NEWSKU", ret.getSku()),
                () -> assertEquals(99, ret.getQty()),
                () -> assertEquals("Test Reason", ret.getReason()),
                () -> assertEquals(LocalDateTime.of(2026, 1, 1, 0, 0), ret.getDate()),
                () -> assertEquals(LocalDate.of(2026, 6, 30), ret.getExpiryDate()),
                () -> assertEquals(ReturnStatus.USABLE, ret.getStatus())
        );
    }
}
