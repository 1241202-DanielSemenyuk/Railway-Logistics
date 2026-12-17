package repository;

import databaseMngt.QueryExecutor;
import graph.Station;

import java.util.List;

public class StationDBRepository {
    private final QueryExecutor queryExecutor;

    public StationDBRepository() {
        this.queryExecutor = QueryExecutor.getInstance();
    }

    public List<Station> getAllStations() {
        return queryExecutor.getAllStations();
    }

    public Station getStationById(int id) {
        return queryExecutor.getStationById(id);
    }
}
