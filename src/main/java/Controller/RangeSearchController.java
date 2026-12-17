package Controller;

import model.RailwaySystem.RailwayMap;
import spatialQuerying.SpatialStation;
import spatialQuerying.StationManager;

import java.util.LinkedList;
import java.util.List;

public class RangeSearchController {

    private final StationManager stationManager;

    public RangeSearchController() {
        stationManager = RailwayMap.getInstance().getStationManager();
    }

    public LinkedList<String> searchByArea(double latMin, double latMax,
                                           double lonMin, double lonMax,
                                           Boolean isCity,
                                           Boolean isMainStation,
                                           String countryFilter) {

        if (stationManager.getStationByLocation() == null) {
            return null; // UI must inform that KD Tree must be created beforehand!
        }

        // Call public method returning List<Station>
        List<SpatialStation> stations = stationManager.searchByArea(
                latMin, latMax,
                lonMin, lonMax,
                isCity,
                isMainStation,
                countryFilter
        );

        // Convert to LinkedList<String> to output in UI
        LinkedList<String> result = new LinkedList<>();
        for (SpatialStation st : stations) {
            result.add(st.getStationName());
        }

        return result;
    }
}
