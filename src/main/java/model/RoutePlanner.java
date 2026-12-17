package model;

import DTO.FreightDTO;
import DTO.LineConnectionDTO;
import graph.Edge;
import graph.Line;
import graph.MapGraph;
import graph.Station;
import repository.LineDBRepository;
import repository.StationDBRepository;

import java.util.*;

public class RoutePlanner {

    private FreightDTO freight;
    private LinkedList<Station> path;
    private Map<GoodType, Integer> loadedCargo;
    private Map<GoodType, Integer> unloadedCargo;

    private final MapGraph<Station, Line> routeGraph;
    private final Map<Integer, Station> stationById;

    public RoutePlanner() {
        this.routeGraph = new MapGraph<>(false);
        this.stationById = new HashMap<>();
        loadNetworkFromDB();
    }

    /**
     * Constructor for testing purposes.
     * 
     * @param testMode ignored, just signature differentiator
     */
    public RoutePlanner(boolean testMode) {
        this.routeGraph = new MapGraph<>(false);
        this.stationById = new HashMap<>();
    }

    public void addTestStation(Station s) {
        routeGraph.addVertex(s);
        stationById.put(s.getId(), s);
    }

    public void addTestLine(Station u, Station v, Line l) {
        routeGraph.addEdge(u, v, l);
    }

    private void loadNetworkFromDB() {
        StationDBRepository stationRepo = new StationDBRepository();
        LineDBRepository lineRepo = new LineDBRepository();

        // Load Stations
        List<Station> stations = stationRepo.getAllStations();
        for (Station st : stations) {
            routeGraph.addVertex(st);
            stationById.put(st.getId(), st);
        }

        // Load Lines/Segments
        List<LineConnectionDTO> connections = lineRepo.getAllSegments();
        for (LineConnectionDTO conn : connections) {
            Station vOrig = stationById.get(conn.getOriginId());
            Station vDest = stationById.get(conn.getDestinationId());

            if (vOrig != null && vDest != null) {
                Line lineData = new Line(conn.getDistance(), 0, 0.0);
                if (routeGraph.edge(vOrig, vDest) == null) {
                    routeGraph.addEdge(vOrig, vDest, lineData);
                }
            }
        }
    }

    public void planRoute(FreightDTO freight, Map<GoodType, Integer> load, Map<GoodType, Integer> unload) {
        this.freight = freight;
        this.loadedCargo = load;
        this.unloadedCargo = unload;

        Station origin = stationById.get(freight.getOriginId());
        Station destination = stationById.get(freight.getDestinationId());

        if (origin != null && destination != null) {
            this.path = calculateShortestPath(origin, destination);
        } else {
            this.path = null;
        }
    }

    private LinkedList<Station> calculateShortestPath(Station origin, Station destination) {
        if (!routeGraph.validVertex(origin) || !routeGraph.validVertex(destination))
            return null;

        Map<Station, Double> dist = new HashMap<>();
        Map<Station, Station> pred = new HashMap<>();
        PriorityQueue<Station> pq = new PriorityQueue<>(Comparator.comparingDouble(dist::get));

        for (Station v : routeGraph.vertices()) {
            dist.put(v, Double.POSITIVE_INFINITY);
            pred.put(v, null);
        }
        dist.put(origin, 0.0);
        pq.add(origin);

        while (!pq.isEmpty()) {
            Station u = pq.poll();
            if (u.equals(destination))
                break;

            if (dist.get(u) == Double.POSITIVE_INFINITY)
                break;

            for (Edge<Station, Line> edge : routeGraph.outgoingEdges(u)) {
                Station v = edge.getVDest();
                double weight = edge.getWeight().getDistance();
                if (dist.get(v) > dist.get(u) + weight) {
                    dist.put(v, dist.get(u) + weight);
                    pred.put(v, u);
                    pq.remove(v);
                    pq.add(v);
                }
            }
        }

        if (dist.get(destination) == Double.POSITIVE_INFINITY)
            return null;

        LinkedList<Station> path = new LinkedList<>();
        Station curr = destination;
        while (curr != null) {
            path.addFirst(curr);
            curr = pred.get(curr);
        }
        return path;
    }

    public LinkedList<Station> getPath() {
        return path;
    }

    public FreightDTO getFreight() {
        return freight;
    }

    public Map<GoodType, Integer> getLoadedCargo() {
        return loadedCargo;
    }

    public Map<GoodType, Integer> getUnloadedCargo() {
        return unloadedCargo;
    }
}
