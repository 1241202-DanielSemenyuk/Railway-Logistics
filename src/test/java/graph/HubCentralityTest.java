package graph;

import Controller.HubCentralityController;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration Test for USEI13 - Rail Hub Centrality Analysis.
 *
 * <p>Context:
 * This test validates the end-to-end execution of the Hub Centrality algorithm
 * using the real Belgian Railway network dataset (stations.csv, lines.csv).
 * It ensures mathematical correctness of the scoring formula, normalization bounds,
 * and validates that the results make sense in a real-world context.</p>
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class HubCentralityTest {

    private static RailNetwork railNetwork;
    private static HubCentralityController controller;
    private static List<HubResult> results;

    // Tolerance for floating point comparisons
    private static final double DELTA = 0.0001;

    @BeforeAll
    void setupAndLoadData() {
        // 1. Initialize Controller and Network
        controller = new HubCentralityController();
        railNetwork = RailNetwork.getInstance();

        // 2. Validate Graph Loading
        Graph<Station, Line> graph = railNetwork.getDirectedGraph();
        assertNotNull(graph, "The graph should be initialized.");
        assertTrue(graph.numVertices() > 0, "The graph should contain vertices (Stations) loaded from CSV.");
        assertTrue(graph.numEdges() > 0, "The graph should contain edges (Lines) loaded from CSV.");

        System.out.println("Integration Test Setup: Loaded " + graph.numVertices() + " stations and " + graph.numEdges() + " lines.");

        // 3. Execute the Analysis once for all tests (Performance optimization)
        long startTime = System.currentTimeMillis();
        results = controller.getHubCentralityRanking();
        long endTime = System.currentTimeMillis();

        System.out.println("Analysis computed in " + (endTime - startTime) + "ms.");
    }

    @Test
    @DisplayName("Verify Result Set Integrity")
    void testResultSetIntegrity() {
        assertNotNull(results, "Result list should not be null.");
        assertFalse(results.isEmpty(), "Result list should not be empty.");
        assertEquals(railNetwork.getDirectedGraph().numVertices(), results.size(),
                "Every station in the graph should have a corresponding result entry.");
    }

    @Test
    @DisplayName("Normalization Bounds Check [0.0 - 1.0]")
    void testNormalizationBounds() {
        boolean foundMaxScore = false;

        for (HubResult result : results) {
            // Check Degree
            assertTrue(result.getDegree() >= 0.0 && result.getDegree() <= 1.0,
                    "Degree should be normalized [0,1]. Value: " + result.getDegree());

            // Check Strength
            assertTrue(result.getStrength() >= 0.0 && result.getStrength() <= 1.0,
                    "Strength should be normalized [0,1]. Value: " + result.getStrength());

            // Check Betweenness
            assertTrue(result.getBetweenness() >= 0.0 && result.getBetweenness() <= 1.0,
                    "Betweenness should be normalized [0,1]. Value: " + result.getBetweenness());

            // Check Harmonic Closeness
            assertTrue(result.getHarmonicCloseness() >= 0.0 && result.getHarmonicCloseness() <= 1.0,
                    "Harmonic Closeness should be normalized [0,1]. Value: " + result.getHarmonicCloseness());

            // Check if we found a 1.0 (Global Max)
            if (Math.abs(result.getHubScore() - 1.0) < DELTA) {
                // Note: It's possible the final weighted score isn't exactly 1.0 if no single station
                // has max in ALL categories, but individual metrics should hit 1.0.
            }
        }

        // Verify that at least one station has the maximum normalized value (1.0) for specific metrics
        boolean hasMaxBetweenness = results.stream().anyMatch(r -> Math.abs(r.getBetweenness() - 1.0) < DELTA);
        boolean hasMaxStrength = results.stream().anyMatch(r -> Math.abs(r.getStrength() - 1.0) < DELTA);

        assertTrue(hasMaxBetweenness, "At least one station should have normalized Betweenness of 1.0");
        assertTrue(hasMaxStrength, "At least one station should have normalized Strength of 1.0");
    }

    @Test
    @DisplayName("TC03: HubScore Formula Validation")
    void testHubScoreFormula() {
        // Formula: Score = (0.35 * Betweenness) + (0.35 * Harmonic) + (0.30 * Strength)

        int sampleSize = Math.min(results.size(), 10);
        for (int i = 0; i < sampleSize; i++) {
            HubResult r = results.get(i);
            double expectedScore = (0.35 * r.getBetweenness()) +
                    (0.35 * r.getHarmonicCloseness()) +
                    (0.30 * r.getStrength());

            assertEquals(expectedScore, r.getHubScore(), DELTA,
                    "HubScore calculation mismatch for station: " + r.getStation().getName());
        }
    }

    @Test
    @DisplayName("TC04: Ranking Order (Descending)")
    void testRankingOrder() {
        for (int i = 0; i < results.size() - 1; i++) {
            HubResult current = results.get(i);
            HubResult next = results.get(i + 1);

            assertTrue(current.getHubScore() >= next.getHubScore(),
                    String.format("Ranking violation at index %d. %s (%.4f) should be >= %s (%.4f)",
                            i, current.getStation().getName(), current.getHubScore(),
                            next.getStation().getName(), next.getHubScore()));
        }
    }

    @Test
    @DisplayName("TC05: Real-world Hub Identification (Sanity Check)")
    void testRealWorldHubs() {
        // In the Belgian network, stations like Gent-St-Pieters (455), Liège-Guillemins (726),
        // Namur (895), Leuven (715), or Ottignies (936) are central hubs.
        // We check if at least one of these appears in the Top 20.

        List<Integer> top20Ids = results.stream()
                .limit(20)
                .map(r -> r.getStation().getId())
                .collect(Collectors.toList());

        // Major hubs IDs identified from stations.csv:
        // 455: Gent-St-Pieters
        // 726: Liège-Guillemins
        // 895: Namur
        // 715: Leuven
        // 936: Ottignies
        Set<Integer> expectedHubIds = Set.of(455, 726, 895, 715, 936);

        boolean foundMajorHub = top20Ids.stream().anyMatch(expectedHubIds::contains);

        assertTrue(foundMajorHub,
                "The algorithm failed to identify major Belgian hubs (IDs: " + expectedHubIds + ") in the top 20. " +
                        "Top 5 found IDs: " + top20Ids.subList(0, Math.min(5, top20Ids.size())));
    }

    @Test
    @DisplayName("TC06: Component Handling & Uniqueness")
    void testComponentHandling() {
        // Ensure that we don't have duplicate stations in the result
        Set<Integer> stationIds = new HashSet<>();
        for (HubResult r : results) {
            assertFalse(stationIds.contains(r.getStation().getId()),
                    "Duplicate station found in results: " + r.getStation().getName());
            stationIds.add(r.getStation().getId());
        }

        // Verify that stations with 0 connections (if any exist in CSV) have 0 score
        // or very low score.
        for (HubResult r : results) {
            int degree = railNetwork.getDirectedGraph().outDegree(r.getStation()) +
                    railNetwork.getDirectedGraph().inDegree(r.getStation());

            if (degree == 0) {
                assertEquals(0.0, r.getHubScore(), DELTA,
                        "Isolated station should have a score of 0.0");
            }
        }
    }
}
