// language: java
package service;

import model.Box;
import model.Item;
import model.Return;
import model.ReturnStatus;
import model.Warehouse;
import repository.ItemRepository;
import Utilities.AuditLogWriter;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class QuarantineService {

    private final ItemRepository itemRepo;
    private final AuditLogWriter auditLog;

    public QuarantineService() {
        this.itemRepo = ItemRepository.getInstance();
        this.auditLog = new AuditLogWriter();
    }

    public String processReturnedItems(Map<String, Return> returnedItems, List<Warehouse> warehouses) {
        if (returnedItems.isEmpty()) return "No returned items to process.";

        List<Return> orderedQueue = orderReturns(returnedItems);
        StringBuilder summary = new StringBuilder("=== Quarantine Inspection Summary ===\n");

        LinkedList<Box> boxesToInsert = new LinkedList<>();
        Map<String, Return> boxToReturn = new HashMap<>();

        for (Return r : orderedQueue) {
            classifyReturn(r);

            if (r.getStatus() == ReturnStatus.UNUSABLE) {
                // all quantity discarded — write immediate log in discard format
                auditLog.write(buildLogLine(r, 0, r.getQty()));
                summary.append("Return ").append(r.getReturnId())
                        .append(" [UNUSABLE] discarded.\n");
            } else if (r.getStatus() == ReturnStatus.USABLE) {
                String boxID = "RET-" + r.getReturnId().substring(3);
                Item item = itemRepo.getBySku(r.getSku());
                Box box = new Box(boxID, r.getSku(), r.getQty(), LocalDateTime.now(), r.getExpiryDate());
                boxesToInsert.add(box);
                boxToReturn.put(boxID, r);

                summary.append("Return ").append(r.getReturnId())
                        .append(" [USABLE] prepared for restock.\n");
            }
        }

        if (!boxesToInsert.isEmpty() && warehouses != null && !warehouses.isEmpty()) {
            List<Box> originalBoxes = new ArrayList<>(boxesToInsert);
            List<Box> remaining = new LinkedList<>(boxesToInsert);
            Collections.sort(remaining);

            for (Warehouse w : warehouses) {
                if (remaining.isEmpty()) break;
                remaining = w.unloadBoxes(remaining);
            }

            Map<String, Integer> leftoverQty = new HashMap<>();
            for (Box b : remaining) {
                leftoverQty.put(b.getBoxID(), b.getQuantity());
            }

            for (Box orig : originalBoxes) {
                int origQty = orig.getQuantity();
                int left = leftoverQty.getOrDefault(orig.getBoxID(), 0);
                int restocked = Math.max(0, origQty - left);
                int discarded = Math.max(0, left);

                Return r = boxToReturn.get(orig.getBoxID());
                if (r != null) {
                    // Only include qtyRestocked/qtyDiscarded when a partial restock occurred
                    auditLog.write(buildLogLine(r, restocked, discarded));
                }
            }

            if (!remaining.isEmpty()) {
                summary.append("*** WARNING: Not all returned boxes could be inserted into warehouses. Remaining boxes:\n");
                for (Box leftover : remaining) {
                    summary.append(leftover.toString()).append("\n");
                }
            } else {
                summary.append("All returned boxes inserted into warehouses.\n");
            }
        } else if (!boxesToInsert.isEmpty()) {
            summary.append("*** WARNING: No warehouses available to insert returned boxes.\n");
            for (Box b : boxesToInsert) {
                Return r = boxToReturn.get(b.getBoxID());
                if (r != null) {
                    auditLog.write(buildLogLine(r, 0, b.getQuantity()));
                }
            }
        }

        summary.append("=== End of Quarantine ===");
        return summary.toString();
    }

    public List<Return> orderReturns(Map<String, Return> returnedItems) {
        return returnedItems.values().stream()
                .sorted(Comparator
                        .comparing(Return::getDate, Comparator.reverseOrder())
                        .thenComparing(Return::getReturnId))
                .collect(Collectors.toList());
    }

    public void classifyReturn(Return r) {
        if (r.getReason().toLowerCase().contains("damaged") ||
                r.getReason().toLowerCase().contains("expired")) {
            r.flagAsUnusable();
        } else {
            r.flagAsUsable();
        }
    }


    private String buildLogLine(Return r, int restockedQty, int discardedQty) {
        if (restockedQty > 0 && discardedQty == 0) {
            return String.format("returnId=%s | sku=%s | action=Restocked | qty=%d",
                    r.getReturnId(), r.getSku(), restockedQty);
        } else if (restockedQty == 0 && discardedQty > 0) {
            return String.format("returnId=%s | sku=%s | action=Discarded | qty=%d",
                    r.getReturnId(), r.getSku(), discardedQty);
        } else if (restockedQty > 0 && discardedQty > 0) {
            int total = restockedQty + discardedQty;
            return String.format("returnId=%s | sku=%s | action=Restocked-Discarded | qty=%d | qtyRestocked=%d | qtyDiscarded=%d",
                    r.getReturnId(), r.getSku(), total, restockedQty, discardedQty);
        } else {
            return String.format("returnId=%s | sku=%s | action=None | qty=0",
                    r.getReturnId(), r.getSku());
        }
    }
}
