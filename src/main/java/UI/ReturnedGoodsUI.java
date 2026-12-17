package UI;

import Controller.ReturnedGoodsController;
import repository.ReturnRepository;
import repository.WarehouseRepository;
import model.Return;
import model.ReturnStatus;
import Utilities.Utility;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * The type Returned goods ui.
 */
public class ReturnedGoodsUI implements Runnable {

    private final ReturnedGoodsController controller;

    /**
     * Instantiates a new Returned goods ui.
     */
    public ReturnedGoodsUI() {
        this.controller = new ReturnedGoodsController();
    }

    @Override
    public void run() {
        System.out.println("\n=== RETURNED GOODS PROCESSING ===");

        var returnRepo = ReturnRepository.getInstance();
        Map<String, Return> returnedItems = returnRepo.getAllReturns();

        // Filter only PENDING returns and keep a stable ordering (newest first)
        List<Return> pendingReturns = returnedItems.values().stream()
                .filter(r -> r.getStatus() == ReturnStatus.PENDING)
                .sorted(Comparator.comparing(Return::getDate, Comparator.nullsLast(Comparator.reverseOrder()))
                        .thenComparing(Return::getReturnId))
                .collect(Collectors.toList());

        if (pendingReturns.isEmpty()) {
            System.out.println("No returned items pending processing.");
            Utility.readIntegerFromConsole("Press 0 to go back: ");
            System.out.println("Returning to previous menu...");
            return;
        }

        System.out.println("Pending returned items (" + pendingReturns.size() + "):");
        pendingReturns.forEach(r -> System.out.println(r.toString()));

        int choice = Utility.readIntegerFromConsole("Proceed with processing returned items? (1 = Yes, 0 = No): ");

        if (choice == 1) {
            controller.processReturnedItems();
            WarehouseRepository.getInstance().list();
        } else {
            System.out.println("Operation cancelled. Returning to previous menu.");
        }
    }
}
