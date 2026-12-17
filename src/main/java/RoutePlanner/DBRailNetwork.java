package RoutePlanner;

import graph.*;
import java.util.*;

public final class DBRailNetwork {

    /** Directed graph populated from Database specifically for Route Planner */
    private final MapGraph<Station, Line> dataBasedirectedGraph;

    private static DBRailNetwork dbRailNetwork;

    /**
     * Private constructor. Initializes graphs and loads data.
     */
    private DBRailNetwork() {
        this.dataBasedirectedGraph = new MapGraph<>(true);
        loadFromDB();
    }

    /**
     * Returns the singleton instance of RailNetwork.
     * Lazily initializes on first call.
     */
    public static DBRailNetwork getInstance() {
        if (dbRailNetwork == null) {
            dbRailNetwork = new DBRailNetwork();
        }
        return dbRailNetwork;
    }

    public Graph<Station, Line> getDataBaseGraph() {
        return dataBasedirectedGraph;
    }

    /**
     * Adds a station to the network (graphs and map).
     *
     * @param s The station to add
     */
    public void addDBStation(Station s) {
        if (s == null)
            return;
        dataBasedirectedGraph.addVertex(s);
    }

    /**
     * Loads stations and railway lines from the Database.
     * Clears existing graph data before loading.
     */
    public void loadFromDB() {
        repository.StationDBRepository stationRepo = new repository.StationDBRepository();
        repository.LineDBRepository lineRepo = new repository.LineDBRepository();

        // Use the separate DB graph instance
        List<Station> currentVertices = new ArrayList<>(dataBasedirectedGraph.vertices());
        for (Station s : currentVertices) {
            dataBasedirectedGraph.removeVertex(s);
        }

        // We do *not* clear stationById or other graphs, preserving CSV data for other
        // features

        // Load Stations
        List<Station> stations = stationRepo.getAllStations();
        Map<Integer, Station> dbStationMap = new HashMap<>();

        for (Station st : stations) {
            dataBasedirectedGraph.addVertex(st);
            dbStationMap.put(st.getId(), st);
        }

        // Load Lines/Segments
        List<DTO.LineConnectionDTO> connections = lineRepo.getAllSegments();
        for (DTO.LineConnectionDTO conn : connections) {
            Station vOrig = dbStationMap.get(conn.getOriginId());
            Station vDest = dbStationMap.get(conn.getDestinationId());

            if (vOrig != null && vDest != null) {
                // Creating Line with distance from DB, capacity=0, cost=0.0 as they are not
                // provided by the simple query
                Line lineData = new Line(conn.getDistance(), 0, 0.0);

                // Avoid duplicate edges if they already exist
                if (dataBasedirectedGraph.edge(vOrig, vDest) == null) {
                    dataBasedirectedGraph.addEdge(vOrig, vDest, lineData);
                }
            }
        }
    }

    public double shortestDistanceDijkstra(Station origin, Station destination) {

        if (origin == null || destination == null)
            return Double.POSITIVE_INFINITY;

        if (!dataBasedirectedGraph.validVertex(origin) || !dataBasedirectedGraph.validVertex(destination))
            return Double.POSITIVE_INFINITY;

        Map<Station, Double> dist = new HashMap<>();
        PriorityQueue<Station> pq = new PriorityQueue<>(Comparator.comparingDouble(dist::get));

        for (Station v : dataBasedirectedGraph.vertices()) {
            dist.put(v, Double.POSITIVE_INFINITY);
        }
        dist.put(origin, 0.0);
        pq.add(origin);

        while (!pq.isEmpty()) {
            Station u = pq.poll();
            if (u.equals(destination))
                break;

            if (dist.get(u) == Double.POSITIVE_INFINITY)
                break;

            for (Edge<Station, Line> edge : dataBasedirectedGraph.outgoingEdges(u)) {
                Station v = edge.getVDest();
                double weight = edge.getWeight().getDistance();
                if (dist.get(v) > dist.get(u) + weight) {
                    dist.put(v, dist.get(u) + weight);
                    // Atualiza prioridade na fila
                    pq.remove(v);
                    pq.add(v);
                }
            }
        }

        return dist.get(destination); // retorna a distância mínima
    }

    public Station getStationById(int stationId) {
        for (Station s : dataBasedirectedGraph.vertices()) {
            if (s.getId() == stationId) {
                return s;
            }
        }
        return null;
    }

    public LinkedList<Station> getShortestPath(Station origin, Station destination) {
        if (origin == null || destination == null)
            return null;
        if (!dataBasedirectedGraph.validVertex(origin) || !dataBasedirectedGraph.validVertex(destination))
            return null;

        Map<Station, Double> dist = new HashMap<>();
        Map<Station, Station> predecessors = new HashMap<>();
        PriorityQueue<Station> pq = new PriorityQueue<>(Comparator.comparingDouble(dist::get));

        for (Station v : dataBasedirectedGraph.vertices()) {
            dist.put(v, Double.POSITIVE_INFINITY);
        }
        dist.put(origin, 0.0);
        pq.add(origin);

        while (!pq.isEmpty()) {
            Station u = pq.poll();
            if (u.equals(destination))
                break;
            if (dist.get(u) == Double.POSITIVE_INFINITY)
                break;

            for (Edge<Station, Line> edge : dataBasedirectedGraph.outgoingEdges(u)) {
                Station v = edge.getVDest();
                double weight = edge.getWeight().getDistance();
                if (dist.get(v) > dist.get(u) + weight) {
                    dist.put(v, dist.get(u) + weight);
                    predecessors.put(v, u);
                    pq.remove(v);
                    pq.add(v);
                }
            }
        }

        if (dist.get(destination) == Double.POSITIVE_INFINITY)
            return null;

        LinkedList<Station> path = new LinkedList<>();
        Station step = destination;
        if (predecessors.get(step) == null && !origin.equals(destination)) {
            return null; // Should be covered by infinity check but just safe
        }
        path.addFirst(step);
        while (predecessors.containsKey(step)) {
            step = predecessors.get(step);
            path.addFirst(step);
        }
        return path;
    }

}
