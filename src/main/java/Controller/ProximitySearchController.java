package Controller;

import model.RailwaySystem.RailwayMap;
import spatialQuerying.StationManager;

import java.util.LinkedList;

public class ProximitySearchController {
    private final StationManager stationManager;
    public ProximitySearchController(){ stationManager = RailwayMap.getInstance().getStationManager();}


    public LinkedList<String> proximitySearch(int n, double latitude, double longitude, String filter){
        if(stationManager.getStationByLocation() == null){
            return null; //UI must inform that KD Tree must be created beforehand!
        }

        return stationManager.proximitySearch(n,latitude,longitude,filter);
    }
}
