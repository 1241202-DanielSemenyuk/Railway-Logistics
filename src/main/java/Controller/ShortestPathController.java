package Controller;

import graph.Line;
import graph.RailNetwork;
import graph.Station;

import java.util.LinkedHashMap;
import java.util.Map;

public class ShortestPathController {

    private final RailNetwork railNetwork;

    public ShortestPathController(){railNetwork = RailNetwork.getInstance();}

    public Map<String, Double> getShortestPath(int originStationId, int destinationStationId){
        Map<String, Double> result = new LinkedHashMap<>();
        Station origin = railNetwork.getStationById(originStationId);
        Station destination = railNetwork.getStationById(destinationStationId);

        Map<Station, Double> shortestPath = railNetwork.getShortestPath(origin, destination); //gets a linked map of stations and the cost to go from one entry to another
        String current;
        for(Station st: shortestPath.keySet()){
            current = st.getName();
            result.put(current,shortestPath.get(st));
        }
        return result;
    }
}
