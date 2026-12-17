package repository;

import spatialQuerying.SpatialStation;

import java.util.*;

public class StationRepository implements Repository<SpatialStation> {

    private static StationRepository instance;

    private final List<SpatialStation> stations;
    private HashMap<String, SpatialStation> stationsByName;

    private StationRepository() {

        this.stationsByName = new HashMap<>();
        this.stations = new ArrayList<>();
    }

    public static StationRepository getInstance() {
        if (instance == null) {
            synchronized (StationRepository.class) {
                if (instance == null) instance = new StationRepository();
            }
        }
        return instance;
    }

    public List<SpatialStation> getAllStations() {
        return new ArrayList<>(stations);
    }


    @Override
    public SpatialStation add(SpatialStation station) {
        stationsByName.put(station.getStationName(),station);
        stations.add(station);
        return station;
    }

    @Override
    public SpatialStation add(String[] parts) {
        return add(create(parts));
    }

    private double safeParseDouble(String s) {
        try {
            if (s != null && !s.trim().isEmpty()) return Double.parseDouble(s.trim());
        } catch (NumberFormatException ignored) {}
        return Double.NaN;
    }

    private boolean safeParseBool(String s) {
        return s != null && Boolean.parseBoolean(s.trim());
    }

    @Override
    public SpatialStation create(String[] parts) {
        // Expected header:
        // 0 country, 1 time_zone, 2 time_zone_group, 3 station, 4 latitude, 5 longitude,
        // 6 is_city, 7 is_main_station, 8 is_airport
        String country = parts.length > 0 ? parts[0] : null;
        String timeZone = parts.length > 1 ? parts[1] : null;
        String timeZoneGroup = parts.length > 2 ? parts[2] : null;
        String stationName = parts.length > 3 ? parts[3] : null;

        double lat = parts.length > 4 ? safeParseDouble(parts[4]) : Double.NaN;
        double lon = parts.length > 5 ? safeParseDouble(parts[5]) : Double.NaN;

        boolean isCity = parts.length > 6 && safeParseBool(parts[6]);
        boolean isMain = parts.length > 7 && safeParseBool(parts[7]);
        boolean isAirport = parts.length > 8 && safeParseBool(parts[8]);

        return new SpatialStation(country, timeZone, timeZoneGroup, stationName, lat, lon, isCity, isMain, isAirport);
    }

    public SpatialStation getStation(String stationName) {
        return stationsByName.get(stationName);
    }

    @Override
    public void list() {
        for(SpatialStation s : stations){
            System.out.println(s);
        }
    }
}
