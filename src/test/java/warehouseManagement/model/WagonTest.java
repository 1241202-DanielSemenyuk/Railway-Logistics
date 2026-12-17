package warehouseManagement.model;

import model.Box;
import model.Wagon;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import repository.ItemRepository;
import model.Item;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class WagonTest {

    @BeforeEach
    void seedRepo() {
        ItemRepository.getInstance().add(new Item("SKU_WAG", "ItemWag", "Cat", "u", 1, 1));
    }

    @Test
    void createParsesPartsAndHandlesOptionalExpiry() {
        Wagon w = new Wagon("WGN_TEST");

        String[] withExpiry = new String[]{w.getWagonId(), "BX100", "SKU_WAG", "5", "2024-01-10", LocalDateTime.of(2023,12,1,10,0).toString()};
        String[] noExpiry   = new String[]{w.getWagonId(), "BX101", "SKU_WAG", "7", "", LocalDateTime.of(2023,12,2,11,0).toString()};

        Box b1 = w.create(withExpiry);
        Box b2 = w.create(noExpiry);

        assertNotNull(b1.getItemExpiryDate());
        assertNull(b2.getItemExpiryDate());
        assertEquals("BX100", b1.getBoxID());
        assertEquals("BX101", b2.getBoxID());

        Box again = w.create(withExpiry);
        assertSame(b1, again);
    }

    @Test
    void unloadBoxesReturnsAndClears() {
        Wagon w = new Wagon("WGN_TEST2");
        // add a couple of boxes
        w.add(new Box("BU1", "SKU_WAG", 2, LocalDateTime.now()));
        w.add(new Box("BU2", "SKU_WAG", 3, LocalDateTime.now()));
        int before = w.getBoxes().size();
        List<Box> list = w.unloadBoxes();
        assertEquals(before, list.size());
        assertTrue(w.getBoxes().isEmpty());
    }
}
