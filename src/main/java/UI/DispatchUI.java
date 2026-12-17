package UI;

import Controller.DispatchController;
import Controller.WagonUnloadingController;
import Utilities.Utility;

import java.util.List;
import java.util.Scanner;

public class DispatchUI implements Runnable{

    private final DispatchController controller;

    private String selectedWarehouse;
    private String selectedItem;
    private int quantity;

    public DispatchUI(){
        this.controller = new DispatchController();
    }

    @Override
    public void run() {
        requestData();
        submitData();
    }

    public void requestData(){
        selectedWarehouse = displayAndSelectWarehouses();
        selectedItem = selectItemToDispatch();
        quantity = requestQuantity();

    }

    public void submitData(){

        controller.dispatchItem(selectedWarehouse,selectedItem,quantity);

    }

    public String selectItemToDispatch() {
        List<String> items = controller.getItems();
        int listSize = items.size();
        int answer = -1;
        String input;

        Scanner sc = new Scanner(System.in);

        if (listSize == 0) {
            System.out.println("No items available to dispatch.");
            return null;
        }

        while (answer < 1 || answer > listSize) {
            System.out.println("Select an item to dispatch:");
            displayItemList(items);  // helper to print the items
            input = sc.nextLine().trim();

            if (Utility.isValidInput(input)) {
                answer = Integer.parseInt(input);
                if (answer < 1 || answer > listSize) {
                    System.out.println("Invalid selection. Please enter a number between 1 and " + listSize + ".");
                }
            } else {
                System.out.println("Invalid input. Please enter a number between 1 and " + listSize + ".");
            }
        }

        return items.get(answer - 1);
    }

    private void displayItemList(List<String> items) {
        for (int i = 0; i < items.size(); i++) {
            System.out.println((i + 1) + ". " + items.get(i));
        }
    }



    public String displayAndSelectWarehouses(){
        List<String> warehouses = controller.getWarehouses();
        int listSize = warehouses.size();
        int answer = -1;

        String input;

        Scanner sc = new Scanner(System.in);

        while (answer < 1 || answer > listSize){
            System.out.println("Select a Warehouse: ");
            displayWarehouseList(warehouses);
            input = sc.nextLine().trim();

            if(Utility.isValidInput(input)){
                answer = Integer.parseInt(input);
                if (answer < 1 || answer > listSize) {
                    System.out.println("Invalid selection. Please enter a number between 1 and " + listSize + ".");
                }
            } else {
                System.out.println("Invalid selection. Please enter a number between 1 and " + listSize + ".");
            }
        }
        return warehouses.get(answer-1);
    }

    public void displayWarehouseList(List<String> warehouses){
        int i = 1;
        for (String w : warehouses) {
            System.out.println("  " + i + " - " + w);
            i++;
        }
    }

    public int requestQuantity() {
        Scanner sc = new Scanner(System.in);
        int quantity = -1;
        String input;

        while (quantity <= 0) {
            System.out.print("Enter the quantity to dispatch: ");
            input = sc.nextLine().trim();

            if (Utility.isValidInput(input)) {
                quantity = Integer.parseInt(input);
                if (quantity <= 0) {
                    System.out.println("Quantity must be greater than 0. Please try again.");
                }
            } else {
                System.out.println("Invalid input. Please enter a positive integer.");
            }
        }

        return quantity;
    }
}
