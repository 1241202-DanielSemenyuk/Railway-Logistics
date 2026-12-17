package graph;

import java.util.*;

/**
 * Analyzes the centrality of stations in the railway network to identify Hubs.
 *
 * Implements centrality metrics for a directed weighted graph.
 *
 * Key Algorithms:
 * 1. Brandes' Algorithm (Weighted) for Betweenness.
 * 2. Harmonic Closeness - For accessibility in disconnected graphs.
 * 3. Weighted Degree (Strength) - Based on Capacity.
 */

public class HubCentralityAnalysis {

    private final Graph<Station, Line> graph;
    private final Map<Station, Double> betweennessScores;
    private final Map<Station, Double> harmonicScores;
    private final Map<Station, Double> strengthScores;
    private final Map<Station, Double> degreeScores;

    public HubCentralityAnalysis(Graph<Station, Line> graph) {
        this.graph = graph;
        this.betweennessScores = new HashMap<>();
        this.harmonicScores = new HashMap<>();
        this.strengthScores = new HashMap<>();
        this.degreeScores = new HashMap<>();
    }

    /**
     * Computes all centrality metrics and aggregates them into a final Hub Score.
     *
     * @return List of HubResult objects sorted by score (descending).
     */
    public List<HubResult> computeHubCentralities() {
        // Initialize scores
        for (Station s : graph.vertices()) {
            betweennessScores.put(s, 0.0);
            harmonicScores.put(s, 0.0);
            strengthScores.put(s, 0.0);
            degreeScores.put(s, 0.0);
        }

        computeStrengthAndDegree();
        computeGlobalCentralities();

        // Normalize metrics to [0, 1]
        Map<Station, Double> normDegree = normalize(degreeScores);
        Map<Station, Double> normStrength = normalize(strengthScores);
        Map<Station, Double> normBetweenness = normalize(betweennessScores);
        Map<Station, Double> normHarmonic = normalize(harmonicScores);

        List<HubResult> results = new ArrayList<>();
        for (Station s : graph.vertices()) {
            double d = normDegree.getOrDefault(s, 0.0);
            double str = normStrength.getOrDefault(s, 0.0);
            double b = normBetweenness.getOrDefault(s, 0.0);
            double h = normHarmonic.getOrDefault(s, 0.0);

            double score = (0.35 * b) + (0.35 * h) + (0.30 * str);

            results.add(new HubResult(s, d, str, b, h, score));
        }

        Collections.sort(results);
        return results;
    }

    /**
     * Computes Strength (Weighted Degree based on Capacity) and simple Degree.
     */
    private void computeStrengthAndDegree() {
        for (Station s : graph.vertices()) {
            // Degree: Number of outgoing edges
            int degree = graph.inDegree(s) + graph.outDegree(s);
            degreeScores.put(s, (double) degree);

            // Strength: Sum of capacities of incoming and outgoing lines
            double strength = 0.0;

            for (Edge<Station, Line> e : graph.outgoingEdges(s)) {
                strength += e.getWeight().getCapacity();
            }
            for (Edge<Station, Line> e : graph.incomingEdges(s)) {
                strength += e.getWeight().getCapacity();
            }
            strengthScores.put(s, strength);
        }
    }

    /**
     * Computes Betweenness Centrality (Brandes) and Harmonic Closeness.
     * Iterates through all nodes as source nodes (Dijkstra).
     */
    private void computeGlobalCentralities() {
        for (Station s : graph.vertices()) {
            runDijkstraForCentrality(s);
        }
    }

    /**
     * Run Dijkstra's algorithm from a start node to compute:
     * 1. Shortest paths for Betweenness accumulation.
     * 2. Distances for Harmonic Closeness.
     *
     * Use a Stack (Deque) for the accumulation phase as per Brandes.
     *
     * @param startNode The source station.
     */
    private void runDijkstraForCentrality(Station startNode) {
        // Data structures for Dijkstra and Brandes
        Map<Station, Double> dist = new HashMap<>();
        Map<Station, Double> sigma = new HashMap<>(); // Number of shortest paths
        Map<Station, Double> delta = new HashMap<>(); // Dependency
        Map<Station, List<Station>> predecessors = new HashMap<>();

        // Stack for accumulation phase (LIFO)
        Deque<Station> stack = new ArrayDeque<>();

        PriorityQueue<Station> pq = new PriorityQueue<>(Comparator.comparingDouble(dist::get));

        for (Station s : graph.vertices()) {
            dist.put(s, Double.POSITIVE_INFINITY);
            sigma.put(s, 0.0);
            delta.put(s, 0.0);
            predecessors.put(s, new ArrayList<>());
        }

        dist.put(startNode, 0.0);
        sigma.put(startNode, 1.0);
        pq.add(startNode);

        while (!pq.isEmpty()) {
            Station u = pq.poll();
            stack.push(u); // Push to stack as we discover/process u

            // Harmonic Closeness Calculation: sum(1 / dist) for all reachable nodes
            if (u != startNode) {
                double d = dist.get(u);
                if (d > 0) {
                    harmonicScores.put(startNode, harmonicScores.get(startNode) + (1.0 / d));
                }
            }

            for (Edge<Station, Line> edge : graph.outgoingEdges(u)) {
                Station v = edge.getVDest();
                double weight = edge.getWeight().getDistance(); // Using distance as weight
                double newDist = dist.get(u) + weight;

                // Path discovery
                if (newDist < dist.get(v)) {
                    dist.put(v, newDist);
                    sigma.put(v, 0.0); // Reset paths count found so far
                    predecessors.get(v).clear();
                    pq.add(v); // Re-insert or update priority
                }

                // Path counting
                if (Double.compare(newDist, dist.get(v)) == 0) {
                    sigma.put(v, sigma.get(v) + sigma.get(u));
                    predecessors.get(v).add(u);
                }
            }
        }

        // Accumulation phase (Brandes): Process nodes in reverse order of discovery
        while (!stack.isEmpty()) {
            Station w = stack.pop();

            // Skip the start node for betweenness accumulation
            if (w == startNode) continue;

            for (Station v : predecessors.get(w)) {
                // dependency formula: delta[v] += (sigma[v] / sigma[w]) * (1 + delta[w])
                if (sigma.get(w) > 0) {
                    double partialDependency = (sigma.get(v) / sigma.get(w)) * (1.0 + delta.get(w));
                    delta.put(v, delta.get(v) + partialDependency);
                }
            }

            // Add w's dependency to its total betweenness score
            if (w != startNode) {
                betweennessScores.put(w, betweennessScores.get(w) + delta.get(w));
            }
        }
    }

    /**
     * Normalizes a score map by dividing all values by the maximum value found.
     * Resulting range: [0, 1].
     *
     * @param rawScores Map of raw scores.
     * @return Map of normalized scores.
     */
    private Map<Station, Double> normalize(Map<Station, Double> rawScores) {
        Map<Station, Double> normalized = new HashMap<>();
        if (rawScores.isEmpty()) return normalized;

        double max = Collections.max(rawScores.values());

        // Avoid division by zero
        if (max == 0) max = 1.0;

        for (Map.Entry<Station, Double> entry : rawScores.entrySet()) {
            normalized.put(entry.getKey(), entry.getValue() / max);
        }
        return normalized;
    }
}
