package Controller;

import graph.RailNetwork;

import java.util.List;

public class FlowBetweenHubsController {

    private final RailNetwork railNetwork;

    public FlowBetweenHubsController(){
        railNetwork = RailNetwork.getInstance();
    }

    public double getFlowBetweenHubs(int originHubId, int destinationHubId){

        if (railNetwork.validateStationIDs(originHubId, destinationHubId)) {
            return railNetwork.getFlowBetweenHubs(originHubId, destinationHubId);
        } else {
            throw new IllegalArgumentException("Invalid hub IDs or no flow data available between the specified hubs.");
        }

    }

}
