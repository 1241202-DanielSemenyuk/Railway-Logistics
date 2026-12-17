package Controller;

import graph.*;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class HubCentralityController {

    /**
     * DTO representing a Station for the UI.
     */
    public record Station(int id, String name) {
    }

    /**
     * Loads stations from the in-memory RailNetwork graph instead of reading the CSV directly.
     *
     * @return List of Station DTOs
     */
    public List<Station> loadStations() {
        List<Station> stations = new ArrayList<>();

        // Access the singleton RailNetwork instance
        RailNetwork railNetwork = RailNetwork.getInstance();

        if (railNetwork == null) {
            return stations;
        }

        // Retrieve the directed graph as requested
        Graph<graph.Station, Line> graph = railNetwork.getDirectedGraph();

        if (graph != null) {
            for (graph.Station s : graph.vertices()) {
                try {
                    // Map graph.Station to the local Station record
                    int id = s.getId();
                    stations.add(new Station(id, s.getName()));
                } catch (NumberFormatException e) {
                    // Ignore stations with non-integer IDs if any
                }
            }
        }

        // Sort by ID for consistent display in the UI
        stations.sort(Comparator.comparingInt(Station::id));

        return stations;
    }

    public List<HubResult> getHubCentralityRanking() {
        RailNetwork railNetwork = RailNetwork.getInstance();
        if (railNetwork == null) return new ArrayList<>();

        Graph<graph.Station, Line> graph = railNetwork.getDirectedGraph();
        HubCentralityAnalysis analysis = new HubCentralityAnalysis(graph);

        return analysis.computeHubCentralities();
    }
}
