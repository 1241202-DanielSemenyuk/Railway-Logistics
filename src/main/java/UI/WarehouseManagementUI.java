package UI;

import Utilities.Utility;

import java.util.Scanner;

public class WarehouseManagementUI implements Runnable {

    private final WagonUnloadingUI wagonUnloadingUI;
    private final DispatchUI dispatchUI;
    private final RelocationUI relocationUI;

    public WarehouseManagementUI() {
        this.wagonUnloadingUI = new WagonUnloadingUI();
        this.dispatchUI = new DispatchUI();
        this.relocationUI = new RelocationUI();
    }

    @Override
    public void run() {
        Scanner sc = new Scanner(System.in);
        int mainOption;

        System.out.println("\n--- WAREHOUSE MANAGEMENT SYSTEM ---");
        showSubMenu();

        System.out.println("Exiting Warehouse Management System. Goodbye!");
    }

    private void showSubMenu() {
        int option;
        do {
            System.out.println("\n--- USEI01 - Warehouse Management ---");
            System.out.println("1 - Unload Cargo to Warehouse");
            System.out.println("2 - Dispatch Products");
            System.out.println("3 - Relocate Products");
            System.out.println("0 - Back to Main Menu");

            option = Utility.readIntegerFromConsole("Select an option: ");

            switch (option) {
                case 1 -> wagonUnloadingUI.run();
                case 2 -> dispatchUI.run();
                case 3 -> relocationUI.run();
                case 0 -> System.out.println("Returning to Main Menu...");
                default -> System.out.println("Invalid option. Try again.");
            }

        } while (option != 0);
    }
}
