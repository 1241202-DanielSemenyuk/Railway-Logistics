package graph;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class RailNetworkBellmanFordTest {

    private RailNetwork railNetwork;

    private static Station makeStation(int id, String name){
        // lat, lon, x, y are irrelevant for graph algorithms here
        return new Station(id, name, 0.0, 0.0, 0.0, 0.0);
    }

    @BeforeEach
    void init(){
        railNetwork = RailNetwork.getInstance();
    }

    @Test
    @DisplayName("shortestPath on empty graph returns false without exceptions")
    void shortestPath_emptyGraph_returnsFalse(){
        Graph<Station, Line> g = new MapGraph<>(true);
        int[] path = new int[g.numVertices()];
        double[] dist = new double[g.numVertices()];
        // origin is not in graph
        boolean hasNeg = railNetwork.shortestPath(g, makeStation(-1, "X"), path, dist);
        assertFalse(hasNeg, "Empty graph should not report a negative cycle");
    }

    @Test
    @DisplayName("single vertex origin only: no cycle and dist(source)=0")
    void shortestPath_singleVertex(){
        Graph<Station, Line> g = new MapGraph<>(true);
        Station a = makeStation(-101, "A");
        g.addVertex(a);
        int[] path = new int[g.numVertices()];
        double[] dist = new double[g.numVertices()];
        boolean hasNeg = railNetwork.shortestPath(g, a, path, dist);
        assertFalse(hasNeg);
        int aKey = g.key(a);
        assertEquals(0.0, dist[aKey], 1e-9);
        assertEquals(-1, path[aKey]);
    }

    @Test
    @DisplayName("graph with negative edge but no negative cycle: correct distances and no cycle")
    void shortestPath_negativeEdge_noCycle(){
        Graph<Station, Line> g = new MapGraph<>(true);
        Station a = makeStation(-201, "A");
        Station b = makeStation(-202, "B");
        Station c = makeStation(-203, "C");
        g.addVertex(a); g.addVertex(b); g.addVertex(c);
        // A->B (2), B->C (-1), A->C (5)
        g.addEdge(a, b, new Line(1.0, 1, 2.0));
        g.addEdge(b, c, new Line(1.0, 1, -1.0));
        g.addEdge(a, c, new Line(1.0, 1, 5.0));

        int[] path = new int[g.numVertices()];
        double[] dist = new double[g.numVertices()];
        boolean hasNeg = railNetwork.shortestPath(g, a, path, dist);
        assertFalse(hasNeg, "No negative cycle should be detected");

        int aKey = g.key(a), bKey = g.key(b), cKey = g.key(c);
        assertEquals(0.0, dist[aKey], 1e-9);
        assertEquals(2.0, dist[bKey], 1e-9);
        assertEquals(1.0, dist[cKey], 1e-9);
        assertEquals(aKey, path[bKey]);
        assertEquals(bKey, path[cKey]);
    }

    @Test
    @DisplayName("detects negative cycle and getNegativeCycle returns non-empty map")
    void detects_negative_cycle_and_extracts_it(){
        // Build the cycle inside the network's directed graph so getNegativeCycle can see it
        Graph<Station, Line> dg = railNetwork.getDirectedGraph();
        Station a = makeStation(-301, "A");
        Station b = makeStation(-302, "B");
        Station c = makeStation(-303, "C");
        dg.addVertex(a); dg.addVertex(b); dg.addVertex(c);
        // A->B (1), B->C (1), C->A (-5) => total cycle cost = -3
        dg.addEdge(a, b, new Line(1.0, 1, 1.0));
        dg.addEdge(b, c, new Line(1.0, 1, 1.0));
        dg.addEdge(c, a, new Line(1.0, 1, -5.0));

        int[] path = new int[dg.numVertices()];
        double[] dist = new double[dg.numVertices()];
        boolean hasNeg = railNetwork.shortestPath(dg, a, path, dist);
        assertTrue(hasNeg, "Negative cycle should be detected by Bellman-Ford");

        Map<Station, Double> cycle = railNetwork.getNegativeCycle(path, dist);
        assertNotNull(cycle, "Cycle map should not be null when a negative cycle exists");
        assertFalse(cycle.isEmpty(), "Cycle map should not be empty");
        // Optional: sum the edge costs present in the cycle map; should be negative
        double sum = 0.0;
        for (Double w : cycle.values()) sum += w;
        assertTrue(sum < 0.0, "Cycle total cost should be negative");
    }

    @Test
    @DisplayName("getShortestPath returns empty map when origin or destination is null")
    void getShortestPath_nullArgs(){
        Map<Station, Double> res1 = railNetwork.getShortestPath(null, null);
        Map<Station, Double> res2 = railNetwork.getShortestPath(null, railNetwork.getStationById(6));
        Map<Station, Double> res3 = railNetwork.getShortestPath(railNetwork.getStationById(6), null);
        assertTrue(res1.isEmpty());
        assertTrue(res2.isEmpty());
        assertTrue(res3.isEmpty());
    }

    @Test
    @DisplayName("getShortestPath origin==destination returns single node with zero cost")
    void getShortestPath_sameOriginDestination(){
        Station some = railNetwork.getStationById(6); // present in CSV
        assertNotNull(some, "Station with id 6 should exist in dataset");
        Map<Station, Double> result = railNetwork.getShortestPath(some, some);
        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(1, result.size(), "Only the origin/destination station should be present");
        Station only = result.keySet().iterator().next();
        assertEquals(some, only);
        assertEquals(0.0, result.get(only), 1e-9);
    }

    @Test
    @DisplayName("Domain dataset: path longer than two stations (SINT-NIKLAAS -> MELSELE)")
    void shortestPath_domain_longerPath(){
        int originId = 1088; // SINT-NIKLAAS
        int destId   = 819;  // MELSELE
        Station origin = railNetwork.getStationById(originId);
        Station dest = railNetwork.getStationById(destId);
        assertNotNull(origin, "Origin station should exist in dataset");
        assertNotNull(dest, "Destination station should exist in dataset");

        Map<Station, Double> pathMap = railNetwork.getShortestPath(origin, dest);
        assertNotNull(pathMap);
        assertFalse(pathMap.isEmpty(), "Path should be found for connected stations");
        // Expect a path longer than two stations
        assertTrue(pathMap.size() >= 3, "At least origin, intermediate(s) and destination should be present");

        Iterator<Map.Entry<Station, Double>> it = pathMap.entrySet().iterator();
        Map.Entry<Station, Double> first = it.next();
        Map.Entry<Station, Double> last = null;
        while (it.hasNext()) last = it.next();

        assertEquals(origin, first.getKey(), "First station should be the origin");
        assertNotNull(last);
        assertEquals(dest, last.getKey(), "Last station should be the destination");
        assertEquals(0.0, first.getValue(), 1e-9, "Origin entry should carry 0 cost in current implementation");

        // Sum per-edge costs to compute total path cost
        double totalCost = 0.0;
        for (Double c : pathMap.values()) {
            totalCost += (c != null ? c : 0.0);
        }

        double expectedTotal = 22.99431633395811;
        assertEquals(expectedTotal, totalCost, 1e-6, "Total path cost should match expected");
    }


    @Test
    @DisplayName("Domain dataset: inject negative cycle among three stations and detect it")
    void detects_negative_cycle_with_domain_stations(){
        Graph<Station, Line> dg = railNetwork.getDirectedGraph();

        // Find three stations in the dataset with no existing edges between them (both directions),
        // to safely add a custom negative cycle for this test.
        List<Station> vertices = new ArrayList<>(dg.vertices());
        Station a = null, b = null, c = null;
        outer:
        for (int i = 0; i < vertices.size(); i++) {
            Station s1 = vertices.get(i);
            for (int j = i + 1; j < vertices.size(); j++) {
                Station s2 = vertices.get(j);
                if (dg.edge(s1, s2) != null || dg.edge(s2, s1) != null) continue;
                for (int k = j + 1; k < vertices.size(); k++) {
                    Station s3 = vertices.get(k);
                    if (dg.edge(s1, s3) != null || dg.edge(s3, s1) != null) continue;
                    if (dg.edge(s2, s3) != null || dg.edge(s3, s2) != null) continue;
                    a = s1; b = s2; c = s3;
                    break outer;
                }
            }
        }
        assertNotNull(a, "Failed to find 3 non-adjacent stations to build a test cycle");
        assertNotNull(b);
        assertNotNull(c);

        // Add a negative cycle: a->b (1), b->c (1), c->a (-5)
        boolean e1 = dg.addEdge(a, b, new Line(1.0, 1, 1.0));
        boolean e2 = dg.addEdge(b, c, new Line(1.0, 1, 1.0));
        boolean e3 = dg.addEdge(c, a, new Line(1.0, 1, -5.0));
        assertTrue(e1 && e2 && e3, "Failed to inject test edges for negative cycle");

        int[] path = new int[dg.numVertices()];
        double[] dist = new double[dg.numVertices()];
        boolean hasNeg = railNetwork.shortestPath(dg, a, path, dist);
        assertTrue(hasNeg, "Negative cycle should be detected by Bellman-Ford");

        Map<Station, Double> cycle = railNetwork.getNegativeCycle(path, dist);
        assertNotNull(cycle, "Cycle map should not be null when a negative cycle exists");
        assertFalse(cycle.isEmpty(), "Cycle map should not be empty");
        double sum = 0.0;
        for (Double w : cycle.values()) sum += w;
        assertTrue(sum < 0.0, "Cycle total cost should be negative");
    }
}
