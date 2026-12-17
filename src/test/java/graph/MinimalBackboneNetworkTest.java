package graph;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class MinimalBackboneNetworkTest {

    private static RailNetwork railNetworkInstance;
    private static Graph<Station, Line> originalGraph;
    private static MinimalBackboneNetwork algorithm;
    private static Graph<Station, Line> mstResult;

    @BeforeAll
    static void setup() {
        File stationsFile = new File("src/main/java/graph/stations.csv");
        File linesFile = new File("src/main/java/graph/lines.csv");

        assertTrue(stationsFile.exists(),
                "CRITICAL: 'stations.csv' not found at " + stationsFile.getAbsolutePath());
        assertTrue(linesFile.exists(),
                "CRITICAL: 'lines.csv' not found at " + linesFile.getAbsolutePath());

        railNetworkInstance = RailNetwork.getInstance();
        originalGraph = railNetworkInstance.getUndirectedGraph();

        // Validate Data Loading
        assertNotNull(originalGraph, "Graph object should not be null");
        assertTrue(originalGraph.numVertices() > 0,
                "Graph should contain vertices loaded from stations.csv");
        assertTrue(originalGraph.numEdges() > 0,
                "Graph should contain edges loaded from lines.csv");

        System.out.println("Integration Test Setup: Loaded " + originalGraph.numVertices() +
                " stations and " + originalGraph.numEdges() + " lines.");

        // Run Algorithm Once for all tests
        algorithm = new MinimalBackboneNetwork(originalGraph);
        mstResult = algorithm.computeMST();
    }

    @Test
    @DisplayName("MST Correctness: Spanning Property & Edge Count (V - Components)")
    void testMSTStructure() {
        int numVertices = mstResult.numVertices();
        int numEdges = mstResult.numEdges();

        // 1. MST must contain all vertices from the original graph
        assertEquals(originalGraph.numVertices(), numVertices,
                "The Backbone Network must include all reachable stations (Spanning Tree).");

        // 2. For a forest, Edges = Vertices - ConnectedComponents
        int connectedComponents = countConnectedComponents(mstResult);
        int expectedEdges = numVertices - connectedComponents;

        assertEquals(expectedEdges, numEdges,
                String.format("For V=%d and %d components, expected edges=%d but got %d",
                        numVertices, connectedComponents, expectedEdges, numEdges));
    }

    @Test
    @DisplayName("MST Correctness: Acyclicity (Tree/Forest Property)")
    void testNoCycles() {
        assertFalse(hasCycle(mstResult),
                "The Minimal Backbone Network must be a Tree/Forest and cannot contain cycles.");
    }

    @Test
    @DisplayName("MST Correctness: Total Weight Minimization")
    void testTotalWeight() {
        double originalTotalWeight = originalGraph.edges().stream()
                .mapToDouble(e -> e.getWeight().getDistance())
                .sum();

        double mstTotalWeight = mstResult.edges().stream()
                .mapToDouble(e -> e.getWeight().getDistance())
                .sum();

        // The backbone must be lighter than the full network (unless the network was already a tree)
        assertTrue(mstTotalWeight <= originalTotalWeight,
                "MST total length must be <= original network total length.");

        assertTrue(mstTotalWeight > 0,
                "MST total length must be greater than 0.");

        System.out.printf("Optimization Result: Original Length: %.2f km -> Backbone Length: %.2f km%n",
                originalTotalWeight, mstTotalWeight);
    }

    @Test
    @DisplayName("Data Integrity: Edges in MST must exist in Original Graph")
    void testEdgesIntegrity() {
        for (Edge<Station, Line> mstEdge : mstResult.edges()) {
            Station vOrig = mstEdge.getVOrig();
            Station vDest = mstEdge.getVDest();

            // Check existence in original graph
            Edge<Station, Line> originalEdge = originalGraph.edge(vOrig, vDest);

            assertNotNull(originalEdge,
                    String.format("MST created a phantom edge between %s and %s that does not exist in source data.",
                            vOrig.getName(), vDest.getName()));

            // Check weight consistency
            assertEquals(mstEdge.getWeight().getDistance(), originalEdge.getWeight().getDistance(), 0.0001,
                    "Edge weight in MST differs from the original line data.");
        }
    }

    @Test
    @DisplayName("DOT Generation: Validates GraphViz format and Coordinate scaling")
    void testDotGeneration() {
        String dotContent = algorithm.generateDOT(mstResult);

        assertNotNull(dotContent, "DOT content should not be null");

        // 1. Header Validation
        assertTrue(dotContent.startsWith("graph MinimalBackbone {"),
                "DOT file must start with 'graph MinimalBackbone {'");

        // 2. Layout Validation
        assertTrue(dotContent.contains("layout=neato;"),
                "DOT file must specify 'neato' layout for geographical accuracy.");

        // 3. Coordinate Validation (Data Integrity)
        // Pick a sample station from the result to verify its coordinates are in the output
        Station sample = mstResult.vertices().iterator().next();

        // The implementation scales coordinates by 0.01
        double expectedX = sample.getX() * 0.01;
        double expectedY = sample.getY() * 0.01;

        // Expected format: "ID" [label="Name", pos="X,Y!"];
        // Using Locale.US to ensure dot separator for decimals
        String expectedPosPart = String.format(Locale.US, "pos=\"%.3f,%.3f!\"", expectedX, expectedY);

        assertTrue(dotContent.contains(expectedPosPart),
                String.format("DOT output missing correct coordinates for station %s (ID: %d). Expected fragment: %s",
                        sample.getName(), sample.getId(), expectedPosPart));
    }

    @Test
    @DisplayName("Efficiency: Algorithm Complexity Check (Time)")
    void testPerformance() {
        algorithm.computeMST();

        long startTime = System.nanoTime();
        algorithm.computeMST();
        long endTime = System.nanoTime();

        long durationMs = (endTime - startTime) / 1_000_000;
        System.out.println("Kruskal's Algorithm Execution Time: " + durationMs + " ms");

        // For a typical railway network (E ~ 200-500), this should be instant (< 200ms).
        // Setting a safe upper bound of 1000ms to account for CI environments.
        assertTrue(durationMs < 1000,
                "Algorithm is too slow! Expected O(E log V) performance.");
    }

    // ====================
    // Helper Methods
    // ====================

    private int countConnectedComponents(Graph<Station, Line> g) {
        Set<Station> visited = new HashSet<>();
        int count = 0;
        for (Station s : g.vertices()) {
            if (!visited.contains(s)) {
                count++;
                dfs(g, s, visited);
            }
        }
        return count;
    }

    private void dfs(Graph<Station, Line> g, Station current, Set<Station> visited) {
        visited.add(current);
        for (Station neighbor : g.adjVertices(current)) {
            if (!visited.contains(neighbor)) {
                dfs(g, neighbor, visited);
            }
        }
    }

    private boolean hasCycle(Graph<Station, Line> g) {
        Set<Station> visited = new HashSet<>();
        for (Station s : g.vertices()) {
            if (!visited.contains(s)) {
                if (hasCycleUtil(g, s, visited, null)) return true;
            }
        }
        return false;
    }

    private boolean hasCycleUtil(Graph<Station, Line> g, Station v, Set<Station> visited, Station parent) {
        visited.add(v);
        for (Station neighbor : g.adjVertices(v)) {
            if (neighbor.equals(parent)) continue;
            if (visited.contains(neighbor)) return true;
            if (hasCycleUtil(g, neighbor, visited, v)) return true;
        }
        return false;
    }
}
