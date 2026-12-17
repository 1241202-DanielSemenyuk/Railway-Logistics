package UI;

import Controller.FlowBetweenHubsController;
import Utilities.Utility;

import java.util.List;

public class FlowBetweenHubsUI {

    private final FlowBetweenHubsController ctrl;

    private int originId;
    private int destinationId;

    public FlowBetweenHubsUI() {
        this.ctrl = new FlowBetweenHubsController();
    }

    public void run() {
        requestData();
        submitData();
    }

    public void requestData() {
        originId = requestStationId("origin");
        do {
            destinationId = requestStationId("destination");
            if (destinationId == originId) {
                System.out.println("Destination station ID must be different from origin. Please try again.");
            }
        } while (destinationId == originId);
    }

    public void submitData() {

        double flow = ctrl.getFlowBetweenHubs(originId, destinationId);

        System.out.printf("The flow between hub %d and hub %d is: %.2f%n", originId, destinationId, flow);

    }

    public int requestStationId(String type) {
        int id;
        do {
            id = Utility.readIntegerFromConsole("Enter " + type + " station ID: ");
            if (id <= 0) {
                System.out.println("Station ID must be valid. Try again.");
            }
        } while (id <= 0);
        return id;
    }

}
