package model.RailwaySystem;

import spatialQuerying.SpatialStation;
import spatialQuerying.StationManager;

import java.util.*;

public final class RailwayMap {

    private final Map<String, Map<String, Line>> map;
    private StationManager stationManager;
    private final HashSet<Line> existingLines;
    private static RailwayMap instance;

    private RailwayMap(List<SpatialStation> stations) {
        this.map = new HashMap<>();
        this.existingLines = new HashSet<>();
        this.stationManager = new StationManager(stations);
    }

    public static RailwayMap getInstance(List<SpatialStation> stations) {
        if (instance == null) {
            instance = new RailwayMap(new ArrayList<>(stations));
        }
        return instance;
    }

    public static RailwayMap getInstance() {
        return instance;
    }


    public void addConnection(String station1, String station2, Line line) {

        if(existingLines.contains(line)){
            throw new RailwayException("Line already exists");
        }

        existingLines.add(line);

        map.computeIfAbsent(station1, k -> new HashMap<>())
                .computeIfAbsent(station2,k -> line);

        map.computeIfAbsent(station2, k -> new HashMap<>())
                .computeIfAbsent(station1, k -> line);
    }


    public Line getLine(String station1, String station2) {
        return map.containsKey(station1) && map.get(station1).containsKey(station2)
                ? map.get(station1).get(station2)
                : null;
    }


    public List<String> getConnectedStations(String station) {
        return map.containsKey(station) ? new ArrayList<>(map.get(station).keySet())  : null;
    }

    public StationManager getStationManager(){
        return stationManager;
    }

    public static void reset() {
        instance = null;
    }
}
