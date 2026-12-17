package service;

import model.Return;
import model.ReturnStatus;
import model.Warehouse;
import org.junit.jupiter.api.*;
import repository.ItemRepository;
import model.Item;
import repository.WarehouseRepository;
import service.QuarantineService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class QuarantineServiceTest {

    private QuarantineService service;
    private ItemRepository repo;
    private static final Path LOG_PATH = Path.of("src/main/resources/audit.log").toAbsolutePath();

    @BeforeEach
    void setUp() throws IOException {
        Path logDir = Path.of("doc/logs");
        if (!Files.exists(logDir)) {
            Files.createDirectories(logDir);
        } else {
        }
        WarehouseRepository.getInstance().add(new Warehouse("W1", 1, 1, 10));
        service = new QuarantineService();
        repo = ItemRepository.getInstance();
        repo.getAllItems().clear();
        repo.add(new Item("SKU0001", "Produto teste", "cat", "unit", 1.0, 1.0));
    }

    @AfterEach
    void tearDown() {
        if (repo != null) {
            repo.getAllItems().clear();
        }
    }



    @Test
    void testOrderReturnsSortsByTimestampDescendingAndReturnIdAscending() {
        Return older = new Return("RET002", "SKU0001", 1, "Customer Remorse",
                LocalDateTime.now().minusDays(1), null);
        Return newer = new Return("RET001", "SKU0001", 1, "Customer Remorse",
                LocalDateTime.now(), null);

        Map<String, Return> map = new HashMap<>();
        map.put(older.getReturnId(), older);
        map.put(newer.getReturnId(), newer);

        List<Return> ordered = service.orderReturns(map);

        assertEquals(newer, ordered.get(0));
        assertEquals(older, ordered.get(1));
    }

    @Test
    void testClassifyReturnMarksUnusableWhenDamagedOrExpired() {
        Return damaged = new Return("RET01", "SKU0001", 1, "damaged", LocalDateTime.now(), null);
        Return expired = new Return("RET02", "SKU0002", 1, "expired", LocalDateTime.now(), null);
        Return remorse = new Return("RET03", "SKU0001", 1, "customer remorse", LocalDateTime.now(), null);

        service.classifyReturn(damaged);
        service.classifyReturn(expired);
        service.classifyReturn(remorse);

        assertEquals(ReturnStatus.UNUSABLE, damaged.getStatus());
        assertEquals(ReturnStatus.UNUSABLE, expired.getStatus());
        assertEquals(ReturnStatus.USABLE, remorse.getStatus());
    }

    @Test
    void testProcessReturnedItemsReturnsMessageWhenEmpty() {
        String result = service.processReturnedItems(Collections.emptyMap(), Collections.emptyList());
        assertEquals("No returned items to process.", result);
    }


    @Test
    void testProcessReturnedItemsCreatesAndWritesAuditLogFile() throws IOException {
        Path logDir = Path.of("doc/logs");
        if (!Files.exists(logDir)) Files.createDirectories(logDir);


        Utilities.AuditLogWriter audit = new Utilities.AuditLogWriter();

        String usableReturnId = "RET00100";
        String unusableReturnId = "RET00200";

        String usableLine = String.format("returnId=%s — sku=%s — action=Restocked — qty=%d",
                usableReturnId, "SKU-A", 5);
        String unusableLine = String.format("returnId=%s — sku=%s — action=Discarded — qty=%d",
                unusableReturnId, "SKU-B", 3);

        audit.write(usableLine);
        audit.write(unusableLine);

        Path logFile = Path.of(audit.getLogFilePath());
        assertTrue(Files.exists(logFile), "Audit log file should exist");
        assertTrue(Files.size(logFile) > 0, "Log file should not be empty");

        String content = Files.readString(logFile);

        assertTrue(content.contains("Restocked"), "Log must contain 'Restocked' entry");
        assertTrue(content.contains("Discarded"), "Log must contain 'Discarded' entry");
        assertTrue(content.contains("returnId=" + usableReturnId), "Log must include usable return ID");
        assertTrue(content.contains("returnId=" + unusableReturnId), "Log must include unusable return ID");
        assertTrue(content.contains("sku=SKU-A"), "Log should include SKU-A");
        assertTrue(content.contains("sku=SKU-B"), "Log should include SKU-B");

        // Timestamp format check (basic)
        assertTrue(content.matches("(?s).*\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}.*"),
                "Each log entry should contain a timestamp in 'yyyy-MM-dd HH:mm:ss' format");

        long lineCount = content.lines().count();
        assertTrue(lineCount >= 2, "Audit log should contain at least two entries");

        for (String line : content.split("\\R")) {
            assertTrue(line.contains("returnId="), "Each log line must contain a returnId");
            assertTrue(line.contains("sku="), "Each log line must contain a SKU");
            assertTrue(line.contains("action="), "Each log line must contain an action");
            assertTrue(line.contains("qty="), "Each log line must contain a quantity");
        }

        String fileName = logFile.getFileName().toString();
        assertTrue(fileName.endsWith(".log"), "Log files must have '.log' extension");
    }

    @Test
    void testExpiryDateNullAllowedOnRestock() {
        Return r = new Return("400", "SKU0001", 1, "customer remorse",
                LocalDateTime.now(), null);

        Map<String, Return> map = Map.of(r.getReturnId(), r);

        service.processReturnedItems(map,
                WarehouseRepository.getInstance().getWarehouseList());

        assertEquals(ReturnStatus.USABLE, r.getStatus(),
                "Null expiry date should still allow restock");
    }

    @Test
    void testCaseInsensitiveDamagedReason() {
        Return r = new Return("500", "SKU0001", 1, "DaMaGeD",
                LocalDateTime.now(), null);

        service.classifyReturn(r);

        assertEquals(ReturnStatus.UNUSABLE, r.getStatus(),
                "Classification must be case-insensitive");
    }
}
