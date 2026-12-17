package graph;

import java.io.*;
import java.util.*;

/**
 * Represents a railway network composed of stations and railway lines.
 * The network is stored both as a directed graph and as an undirected graph.
 */
public final class RailNetwork {

    /**
     * Directed representation of the rail network
     */
    private final MapGraph<Station, Line> directedGraph;

    /**
     * Undirected representation of the rail network
     */
    private final MapGraph<Station, Line> undirectedGraph;


    /**
     * Map used to retrieve stations by their identifier
     */
    private final Map<Integer, Station> stationById;

    private static RailNetwork railNetwork;

    /**
     * Private constructor. Initializes graphs and loads data.
     */
    private RailNetwork() {
        this.directedGraph = new MapGraph<>(true);
        this.undirectedGraph = new MapGraph<>(false);
        this.stationById = new HashMap<>();
        try {
            loadFromCSV();
        } catch (IOException e) {
            System.err.println("Failed to load rail network data: " + e.getMessage());
        }
    }

    /**
     * Returns the singleton instance of RailNetwork.
     * Lazily initializes on first call.
     */
    public static RailNetwork getInstance() {
        if (railNetwork == null) {
            railNetwork = new RailNetwork();
        }
        return railNetwork;
    }

    /**
     * Loads stations and railway lines from CSV files.
     * Stations are added as vertices and lines are added as edges.
     *
     * @throws IOException if an error occurs while reading the files
     */
    public void loadFromCSV() throws IOException {
        String stationsFile = "src/main/java/graph/stations.csv";
        String linesFile = "src/main/java/graph/lines.csv";

        try (BufferedReader br = new BufferedReader(new FileReader(stationsFile))) {
            br.readLine(); // skip header
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty())
                    continue;

                String[] s = line.split(",");
                if (s.length < 6)
                    continue;

                try {
                    Station st = new Station(
                            Integer.parseInt(s[0].trim()),
                            s[1].trim(),
                            Double.parseDouble(s[2].trim()),
                            Double.parseDouble(s[3].trim()),
                            Double.parseDouble(s[4].trim()),
                            Double.parseDouble(s[5].trim()));

                    directedGraph.addVertex(st);
                    undirectedGraph.addVertex(st);
                    stationById.put(st.getId(), st);

                } catch (NumberFormatException e) {
                    System.err.println("Formatation error at line (Stations): " + line);
                }
            }
        }

        try (BufferedReader br = new BufferedReader(new FileReader(linesFile))) {
            br.readLine(); // skip header
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty())
                    continue;

                String[] l = line.split(",");
                if (l.length < 5)
                    continue;

                try {
                    int idOrig = Integer.parseInt(l[0].trim());
                    int idDest = Integer.parseInt(l[1].trim());

                    Station vOrig = stationById.get(idOrig);
                    Station vDest = stationById.get(idDest);

                    if (vOrig != null && vDest != null) {
                        Line lineData = new Line(
                                Double.parseDouble(l[2].trim()),
                                Integer.parseInt(l[3].trim()),
                                Double.parseDouble(l[4].trim()));

                        directedGraph.addEdge(vOrig, vDest, lineData);
                        undirectedGraph.addEdge(vOrig, vDest, lineData);
                    }

                } catch (NumberFormatException e) {
                    System.err.println("Formatation error at line (Lines): " + line);
                }
            }
        }
    }

    /**
     * Returns the directed graph of the railway network.
     *
     * @return directed graph
     */
    public Graph<Station, Line> getDirectedGraph() {
        return directedGraph;
    }

    /**
     * Returns the undirected graph of the railway network.
     *
     * @return undirected graph
     */
    public Graph<Station, Line> getUndirectedGraph() {
        return undirectedGraph;
    }

    public Station getStationById(int id) {
        return stationById.get(id);
    }

    public boolean shortestPath(Graph<Station, Line> directedGraph, Station origin, int[] path, double[] dist) {

        int sourceKey = directedGraph.key(origin);
        int V = directedGraph.numVertices();
        if (sourceKey < 0 || V == 0) {
            return false;
        }

        for (Station st : directedGraph.vertices()) {
            int k = directedGraph.key(st);
            dist[k] = Double.POSITIVE_INFINITY;
            path[k] = -1;
        }
        dist[sourceKey] = 0;

        // Bellman-Ford relaxation: V-1 iterations
        for (int i = 0; i < V - 1; i++) {
            boolean updated = false;
            for (Station u : directedGraph.vertices()) {

                int uKey = directedGraph.key(u);
                if (dist[uKey] == Double.POSITIVE_INFINITY) {
                    continue;
                }

                for (Station v : directedGraph.adjVertices(u)) {

                    int vKey = directedGraph.key(v);
                    Edge<Station, Line> edge = directedGraph.edge(u, v);
                    if (edge == null)
                        continue;
                    double weight = edge.getWeight().getCost();

                    if (dist[vKey] > dist[uKey] + weight) {
                        dist[vKey] = dist[uKey] + weight;
                        path[vKey] = uKey;
                        updated = true;
                    }
                }
            }
            if (!updated)
                break; // early stop
        }

        // determine negative cycle: if we can relax further, there's a cycle
        for (Station u : directedGraph.vertices()) {
            int uKey = directedGraph.key(u);

            if (dist[uKey] == Double.POSITIVE_INFINITY)
                continue;

            for (Station v : directedGraph.adjVertices(u)) {
                int vKey = directedGraph.key(v);
                Edge<Station, Line> edge = directedGraph.edge(u, v);
                if (edge == null)
                    continue;
                double weight = edge.getWeight().getCost();

                if (dist[vKey] > dist[uKey] + weight) {
                    return true;
                }
            }
        }

        return false;

    }

    public Map<Station, Double> getNegativeCycle(int[] path, double[] dist) {
        int cycleStart = -1;

        // Find a vertex involved in the negative cycle
        for (Station u : directedGraph.vertices()) {
            int uKey = directedGraph.key(u);
            for (Station v : directedGraph.adjVertices(u)) {
                int vKey = directedGraph.key(v);
                Edge<Station, Line> edge = directedGraph.edge(u, v);
                if (edge == null)
                    continue;
                double weight = edge.getWeight().getCost();
                if (dist[vKey] > dist[uKey] + weight) {
                    cycleStart = vKey;
                    break;
                }
            }
            if (cycleStart != -1)
                break;
        }

        if (cycleStart == -1) {
            // No negative cycle found (possibly an error)
            return null;
        }

        Map<Station, Double> cycleMap = new LinkedHashMap<>();
        int V = directedGraph.numVertices();
        int current = cycleStart;

        // Move back V times to ensure we are inside the cycle
        for (int i = 0; i < V; i++) {
            if (current < 0 || current >= path.length)
                return null;
            current = path[current];
            if (current == -1)
                return null;
        }

        int start = current;

        do {
            int prev = path[current];
            if (prev < 0)
                break;
            Station prevStation = directedGraph.vertex(prev);
            Station currStation = directedGraph.vertex(current);
            if (prevStation == null || currStation == null)
                break;
            Edge<Station, Line> edge = directedGraph.edge(prevStation, currStation);
            double cost = (edge != null) ? edge.getWeight().getCost() : 0.0;
            cycleMap.put(prevStation, cost);
            current = prev;
        } while (current != start);

        return cycleMap.isEmpty() ? null : cycleMap;
    }

    public Map<Station, Double> getShortestPath(Station origin, Station destination) {
        Map<Station, Double> result = new LinkedHashMap<>();
        if (origin == null || destination == null)
            return result;
        if (origin == destination) {
            result.put(origin, 0.0);
            return result;
        }

        int[] path = new int[directedGraph.numVertices()];
        double[] dist = new double[directedGraph.numVertices()];

        boolean hasNegativeCycle = shortestPath(directedGraph, origin, path, dist);

        if (hasNegativeCycle) {
            Map<Station, Double> cycle = getNegativeCycle(path, dist);
            return cycle != null ? cycle : result;
        }
        // No negative cycle: reconstruct path
        int destKey = directedGraph.key(destination);
        if (destKey < 0)
            return result;
        if (destKey >= 0 && (destKey >= dist.length || Double.isInfinite(dist[destKey]))) {
            // destination unreachable
            return result;
        }

        int curr = destKey;
        while (curr != -1) {
            Station currStation = directedGraph.vertex(curr);
            int prev = path[curr];
            double cost = 0.0;
            if (prev != -1) {
                Edge<Station, Line> e = directedGraph.edge(directedGraph.vertex(prev), currStation);
                if (e != null)
                    cost = e.getWeight().getCost();
            }
            result.put(currStation, cost);
            curr = prev;
        }

        Map<Station, Double> orderedResult = new LinkedHashMap<>();
        List<Station> keys = new ArrayList<>(result.keySet());
        Collections.reverse(keys);
        for (Station st : keys) {
            orderedResult.put(st, result.get(st));
        }

        return orderedResult;
    }

    /**
     * Computes a directed upgrade plan for stations based on their dependency
     * graph.
     *
     * <p>
     * If the graph has no cycles, a topological order of stations is returned.
     * If cycles exist, all stations involved in at least one cycle are returned as
     * SCCs.
     * </p>
     *
     * @return a PlanResult containing either the topological order or the cycles
     */
    public PlanResult directedUpgradePlan() {
        // List to store stations in topological order
        List<Station> orderStations = new LinkedList<>();

        // Perform topological sort; returns true if graph is acyclic
        boolean noCycle = directedGraph.topologicalSort(orderStations);

        if (noCycle) {
            // No cycles: return topological order and empty cycle list
            return new PlanResult(orderStations, Collections.emptyList());
        } else {
            // Cycles detected: find all strongly connected components (SCCs)
            ArrayList<LinkedList<Station>> sccs = directedGraph.findStronglyConnectedComponents();
            List<Set<Station>> cycles = new ArrayList<>();

            // Filter SCCs that actually form cycles
            for (LinkedList<Station> comp : sccs) {
                boolean isCycle = comp.size() > 1;
                if (!isCycle && comp.size() == 1) {
                    Station v = comp.get(0);
                    // Check for self-loop
                    isCycle = directedGraph.edge(v, v) != null;
                }
                if (!isCycle)
                    continue;

                // Add SCC as a set to cycles list
                cycles.add(new HashSet<>(comp));
            }

            // Return empty topological order and the cycles
            return new PlanResult(Collections.emptyList(), cycles);
        }
    }

    public boolean validateStationIDs(int originHubId, int destinationHubId) {
        return stationById.containsKey(originHubId)
                && stationById.containsKey(destinationHubId)
                && originHubId != destinationHubId;
    }

    public double getFlowBetweenHubs(int originHubId, int destinationHubId) {
        Station source = stationById.get(originHubId);
        Station sink = stationById.get(destinationHubId);

        if (source == null || sink == null)
            return 0;

        int s = directedGraph.key(source);
        int t = directedGraph.key(sink);
        if (s < 0 || t < 0)
            return 0;

        // build adjacency list of capacities
        Map<Integer, Map<Integer, Double>> capacity = new HashMap<>();
        for (Station u : directedGraph.vertices()) {
            int uKey = directedGraph.key(u);
            capacity.putIfAbsent(uKey, new HashMap<>());
            for (Edge<Station, Line> e : directedGraph.outgoingEdges(u)) {
                int vKey = directedGraph.key(e.getVDest());
                capacity.get(uKey).merge(vKey, (double) e.getWeight().getCapacity(), Double::sum);
            }
        }

        return edmondsKarp(capacity, s, t);
    }

    private boolean bfs(Map<Integer, Map<Integer, Double>> residual, int s, int t, int[] parent, int n) {
        Arrays.fill(parent, -1);
        parent[s] = -2;

        Queue<Integer> q = new LinkedList<>();
        q.add(s);

        while (!q.isEmpty()) {
            int u = q.poll();
            for (Map.Entry<Integer, Double> entry : residual.getOrDefault(u, Map.of()).entrySet()) {
                int v = entry.getKey();
                double cap = entry.getValue();
                if (parent[v] == -1 && cap > 0) {
                    parent[v] = u;
                    if (v == t)
                        return true;
                    q.add(v);
                }
            }
        }

        return false;
    }

    private double edmondsKarp(Map<Integer, Map<Integer, Double>> capacity, int s, int t) {
        int n = capacity.size();
        Map<Integer, Map<Integer, Double>> residual = new HashMap<>();
        for (int u : capacity.keySet()) {
            residual.put(u, new HashMap<>(capacity.get(u)));
        }

        double maxFlow = 0;
        int[] parent = new int[n];

        while (bfs(residual, s, t, parent, n)) {
            double flow = Double.POSITIVE_INFINITY;
            int v = t;

            // minimum capacity along the augmenting path
            while (v != s) {
                int u = parent[v];
                flow = Math.min(flow, residual.get(u).get(v));
                v = u;
            }

            // update residual capacities
            v = t;
            while (v != s) {
                int u = parent[v];
                residual.get(u).put(v, residual.get(u).get(v) - flow);
                residual.computeIfAbsent(v, k -> new HashMap<>());
                residual.get(v).put(u, residual.get(v).getOrDefault(u, 0.0) + flow);
                v = u;
            }

            maxFlow += flow;
        }

        return maxFlow;
    }

}