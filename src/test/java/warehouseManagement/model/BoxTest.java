package warehouseManagement.model;

import model.Box;
import model.Coordinate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import repository.ItemRepository;
import model.Item;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

public class BoxTest {

    @BeforeEach
    void seedRepo() {
        ItemRepository.getInstance().add(new Item("SKU_BOX", "ItemBox", "Cat", "u", 1, 1));
    }

    @Test
    void compareToOrdersByExpiryThenReceivedAtThenId() {
        Box early = new Box("BX1", "SKU_BOX", 1, LocalDateTime.of(2025,1,1,10,0));
        early.setItemExpiryDate(LocalDate.of(2025,2,1));

        Box late = new Box("BX2", "SKU_BOX", 1, LocalDateTime.of(2025,1,2,10,0));
        late.setItemExpiryDate(LocalDate.of(2025,3,1));

        Box noExpiry = new Box("BX3", "SKU_BOX", 1, LocalDateTime.of(2025,1,3,10,0));

        // Non-null expiry before null expiry
        assertTrue(early.compareTo(noExpiry) < 0);
        assertTrue(late.compareTo(noExpiry) < 0);
        // Earlier expiry before later expiry
        assertTrue(early.compareTo(late) < 0);
        // When expiry equal, compare by receivedAt then id
        Box sameExpiryEarlierReceived = new Box("BX4", "SKU_BOX", 1, LocalDateTime.of(2025,1,1,9,0));
        sameExpiryEarlierReceived.setItemExpiryDate(LocalDate.of(2025,2,1));
        assertTrue(sameExpiryEarlierReceived.compareTo(early) < 0);
    }

    @Test
    void setCoordinateIsDefensiveCopy() {
        Coordinate original = new Coordinate(1,1,1);
        Box b = new Box("BXC1", "SKU_BOX", 2, LocalDateTime.now());
        b.setCoordinate(original);
        assertEquals(original, b.getCoordinate());
        assertNotSame(original, b.getCoordinate());
    }

    @Test
    void checkAndRemoveStock() {
        Box target = new Box("BXT", "SKU_BOX", 10, LocalDateTime.now());
        assertTrue(target.checkStock(5));
        int before = target.getQuantity();
        target.removeStock(3);
        assertEquals(before - 3, target.getQuantity());
    }
}
