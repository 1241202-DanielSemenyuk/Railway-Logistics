package UI;

import Controller.OrderEligibilityAllocationController;

import java.util.Scanner;

public class OrderEigibilityAllocationUI {
    private final OrderEligibilityAllocationController ctrl;
    private int trolleyWeight = 0;
    private int packingHeuristic = 0;

    public OrderEigibilityAllocationUI (){ this.ctrl = new OrderEligibilityAllocationController();}

    public void run(){
        requestData();
        submitData();
    }

    public void submitData(){
        ctrl.processOrders(trolleyWeight,packingHeuristic);
    }

    public void requestData(){
        trolleyWeight = requestTrolleyWeight();
        // packing heuristic == 1 -> first fit
        // packing heuristic == 2 -> first fit decreasing
        // packing heuristic == 3 -> best fit decreasing
        packingHeuristic = requestPackingHeuristic();
    }

    private int requestPackingHeuristic() {
        int heuristic = -1;
        Scanner scanner = new Scanner(System.in);
        while (heuristic < 1 || heuristic > 3) {
            System.out.println("---Select packing heuristic---");
            System.out.println("1 - First fit");
            System.out.println("2 - First fit decreasing");
            System.out.println("3 - Best fit decreasing");
            System.out.println("Please select an option:");
            heuristic = scanner.nextInt();
        }

        return heuristic;
    }

    private int requestTrolleyWeight(){
        Scanner scanner = new Scanner(System.in);
        System.out.println("What is the maximum trolley weight (KG) ?");
        return scanner.nextInt();
    }
}
