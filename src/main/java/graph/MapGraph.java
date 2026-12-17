package graph;

import java.util.*;
import java.util.function.Predicate;

/**
 * Graph implementation based on adjacency maps.
 * Vertices are stored in a map and each vertex keeps a map of outgoing edges.
 * Automatically maintains in-degrees for vertices.
 *
 * @param <V> type of the vertices
 * @param <E> type of the edge weight
 */
public class MapGraph<V, E> implements Graph<V, E> {

    /**
     * Indicates whether the graph is directed.
     * True for directed graphs, false for undirected graphs.
     */
    private final boolean isDirected;

    /**
     * Adjacency map storing vertices and their outgoing edges.
     * Each key is a vertex and its value is a map from adjacent vertex to Edge object.
     */
    private final Map<V, Map<V, Edge<V, E>>> adjMap = new LinkedHashMap<>();

    /** Map that stores for each vertex object, its internal algorithm index
     * Implemented since the dataset doesn't use sequencial id's therefore they are unfit to be the key*/
    private final Map<V, Integer> vertexKeyMap = new HashMap<>();

    /** List contains all internal algorithm keys */
    private final List<V> keyVertexList = new ArrayList<>();


    /**
     * Map storing the in-degree of each vertex.
     * In-degree is updated automatically when edges are added/removed.
     */
    private final Map<V, Integer> degreeMap = new HashMap<>();

    /**
     * Creates a new MapGraph instance.
     *
     * @param directed whether the graph should be directed
     */

    public MapGraph(boolean directed) {
        this.isDirected = directed;
    }

    /**
     * Returns if the graph is directed.
     *
     * @return true if directed, false otherwise
     */
    @Override
    public boolean isDirected() {
        return isDirected;
    }

    /**
     * Returns the number of vertices currently in the graph.
     *
     * @return number of vertices
     */
    @Override
    public int numVertices() {
        return adjMap.size();
    }

    /**
     * Returns a list containing all vertices in insertion order.
     *
     * @return list of vertices
     */
    @Override
    public ArrayList<V> vertices() {
        return new ArrayList<>(adjMap.keySet());
    }

    /**
     * Checks whether a vertex exists in the graph.
     *
     * @param vert vertex to check
     * @return true if vertex exists, false otherwise
     */
    @Override
    public boolean validVertex(V vert) {
        return adjMap.containsKey(vert);
    }

    /**
     * Computes and returns an integer key for the given vertex.
     * This implementation uses {@code hashCode()} of the vertex.
     *
     * @param vert vertex whose key is requested
     * @return integer key (hash code)
     */
    @Override
    public int key(V vert) { return vertexKeyMap.getOrDefault(vert, -1);}


    /**
     * Returns a vertex that matches the provided integer key.
     * The key is compared against each vertex's {@code hashCode()}.
     *
     * @param key integer key previously returned by {@link #key(Object)}
     * @return the matching vertex, or {@code null} if not found
     */
    @Override
    public V vertex(int key) {
        if (key < 0 || key >= keyVertexList.size()) return null;
        return keyVertexList.get(key);
    }

    /**
     * Returns the first vertex that matches the given predicate.
     *
     * @param p predicate used to filter vertices
     * @return the first matching vertex or {@code null} if none match
     */
    @Override
    public V vertex(Predicate<V> p) {
        return adjMap.keySet().stream().filter(p).findFirst().orElse(null);
    }

    /**
     * Returns the collection of adjacent (outgoing) vertices for the given vertex.
     *
     * @param vert vertex whose adjacency list is requested
     * @return collection of adjacent vertices, or {@code null} if vertex is invalid
     */
    @Override
    public Collection<V> adjVertices(V vert) {
        if (!validVertex(vert)) return null;
        return adjMap.get(vert).keySet();
    }

    /**
     * Returns the total number of edges in the graph.
     * For undirected graphs each stored pair is counted once.
     *
     * @return number of edges in the graph
     */
    @Override
    public int numEdges() {
        int count = 0;
        for (V v : adjMap.keySet()) {
            count += adjMap.get(v).size();
        }
        return isDirected ? count : count / 2;
    }

    /**
     * Returns a collection with all Edge objects present in the graph.
     *
     * @return collection of edges
     */
    @Override
    public Collection<Edge<V, E>> edges() {
        List<Edge<V, E>> allEdges = new ArrayList<>();
        for (V v : adjMap.keySet()) {
            allEdges.addAll(adjMap.get(v).values());
        }
        return allEdges;
    }

    /**
     * Returns the edge object from {@code vOrig} to {@code vDest}.
     *
     * @param vOrig origin vertex
     * @param vDest destination vertex
     * @return the Edge object, or {@code null} if no such edge or vertices invalid
     */
    @Override
    public Edge<V, E> edge(V vOrig, V vDest) {
        if (!validVertex(vOrig) || !validVertex(vDest)) return null;
        return adjMap.get(vOrig).get(vDest);
    }

    /**
     * Returns the edge object identified by integer keys of origin and destination.
     *
     * @param vOrigKey integer key of origin vertex
     * @param vDestKey integer key of destination vertex
     * @return the Edge object, or {@code null} if not found
     */
    @Override
    public Edge<V, E> edge(int vOrigKey, int vDestKey) {
        V vOrig = vertex(vOrigKey);
        V vDest = vertex(vDestKey);
        return edge(vOrig, vDest);
    }

    /**
     * Returns the out-degree (number of outgoing edges) of a vertex.
     *
     * @param vert vertex to query
     * @return out-degree or -1 if vertex is invalid
     */
    @Override
    public int outDegree(V vert) {
        if (!validVertex(vert)) return -1;
        return adjMap.get(vert).size();
    }

    /**
     * Returns the in-degree (number of incoming edges) of a vertex.
     *
     * @param vert vertex to query
     * @return in-degree or -1 if vertex is invalid
     */
    @Override
    public int inDegree(V vert) {
        if (!validVertex(vert)) return -1;
        return degreeMap.get(vert);
    }

    /**
     * Returns the collection of outgoing Edge objects for a given vertex.
     *
     * @param vert vertex to query
     * @return collection of outgoing edges, or {@code null} if vertex is invalid
     */
    @Override
    public Collection<Edge<V, E>> outgoingEdges(V vert) {
        if (!validVertex(vert)) return null;
        return adjMap.get(vert).values();
    }

    /**
     * Returns the collection of incoming Edge objects for a given vertex.
     * This method iterates over all edges to find those with destination equal to {@code vert}.
     *
     * @param vert vertex to query
     * @return collection of incoming edges
     */
    @Override
    public Collection<Edge<V, E>> incomingEdges(V vert) {
        List<Edge<V, E>> incEdges = new ArrayList<>();
        for (Edge<V, E> e : edges()) {
            if (e.getVDest().equals(vert)) incEdges.add(e);
        }
        return incEdges;
    }

    // --- MODIFICATION METHODS ---

    /**
     * Adds a vertex to the graph and initializes its in-degree counter.
     *
     * @param vert vertex to add; must not be null and must not already exist
     * @return {@code true} if the vertex was added, {@code false} otherwise
     */
    @Override
    public boolean addVertex(V vert) {
        if (vert == null || validVertex(vert)) return false;

        adjMap.put(vert, new LinkedHashMap<>());

        int key = keyVertexList.size();
        vertexKeyMap.put(vert, key);
        keyVertexList.add(vert);

        degreeMap.put(vert, 0); // initialize in-degree
        return true;
    }

    /**
     * Adds a directed edge from {@code vOrig} to {@code vDest} with the provided weight.
     * For undirected graphs, the symmetric edge is also added.
     * In-degree counters are updated accordingly.
     *
     * @param vOrig  origin vertex (must exist)
     * @param vDest  destination vertex (must exist)
     * @param weight edge weight (may be null)
     * @return {@code true} if the edge was added, {@code false} otherwise
     */
    @Override
    public boolean addEdge(V vOrig, V vDest, E weight) {
        if (vOrig == null || vDest == null || !validVertex(vOrig) || !validVertex(vDest))
            return false;
        if (edge(vOrig, vDest) != null) return false;

        Edge<V, E> edge = new Edge<>(vOrig, vDest, weight);
        adjMap.get(vOrig).put(vDest, edge);

        // Update in-degree of destination
        degreeMap.put(vDest, degreeMap.get(vDest) + 1);

        if (!isDirected) {
            // For undirected graphs add reverse edge and update in-degree of origin
            Edge<V, E> reverseEdge = new Edge<>(vDest, vOrig, weight);
            adjMap.get(vDest).put(vOrig, reverseEdge);
            degreeMap.put(vOrig, degreeMap.get(vOrig) + 1);
        }
        return true;
    }

    /**
     * Removes a vertex and all associated edges from the graph.
     * Updates in-degree counters of affected vertices.
     *
     * @param vert vertex to remove
     * @return {@code true} if the vertex was removed, {@code false} if vertex didn't exist
     */
    @Override
    public boolean removeVertex(V vert) {
        if (!validVertex(vert)) return false;

        // Decrease in-degree for every vertex that this vertex pointed to
        for (Edge<V, E> edge : adjMap.get(vert).values()) {
            V target = edge.getVDest();
            degreeMap.put(target, degreeMap.get(target) - 1);
        }

        // Remove incoming edges to 'vert' from all other vertices
        for (V v : adjMap.keySet()) {
            adjMap.get(v).remove(vert);
        }

        // Remove vertex from adjacency and degree maps
        adjMap.remove(vert);
        degreeMap.remove(vert);

        return true;
    }

    /**
     * Removes the edge from {@code vOrig} to {@code vDest}.
     * For undirected graphs, the symmetric edge is also removed.
     * In-degree counters are updated accordingly.
     *
     * @param vOrig origin vertex
     * @param vDest destination vertex
     * @return {@code true} if the edge existed and was removed, {@code false} otherwise
     */
    @Override
    public boolean removeEdge(V vOrig, V vDest) {
        if (edge(vOrig, vDest) == null) return false;

        adjMap.get(vOrig).remove(vDest);
        degreeMap.put(vDest, degreeMap.get(vDest) - 1);

        if (!isDirected) {
            adjMap.get(vDest).remove(vOrig);
            degreeMap.put(vOrig, degreeMap.get(vOrig) - 1);
        }
        return true;
    }

    /**
     * Produces a shallow clone of the graph structure (vertices and edges).
     * The vertices and edge objects are re-used (not deep-copied).
     *
     * @return a new MapGraph instance containing the same vertices and edges
     */
    @Override
    public MapGraph<V, E> clone() {
        MapGraph<V, E> newGraph = new MapGraph<>(this.isDirected);
        for (V v : vertices()) {
            newGraph.addVertex(v);
        }
        for (Edge<V, E> e : edges()) {
            newGraph.addEdge(e.getVOrig(), e.getVDest(), e.getWeight());
        }
        return newGraph;
    }

    // --- ALGORITHMS ---

    /**
     * Performs a topological sort and fills the provided list with vertices
     * in topological order if the graph is acyclic.
     *
     * @param topSort list that will be populated with vertices in topological order
     * @return {@code true} if the graph is acyclic and topological order is complete,
     *         {@code false} if a cycle is detected
     */
    public boolean topologicalSort(List<V> topSort) {
        // Use a local copy of in-degree map to avoid modifying the global counters
        Map<V, Integer> localInDegree = new HashMap<>(this.degreeMap);
        Queue<V> aux = new ArrayDeque<>();

        // Enqueue vertices with in-degree 0
        for (V v : localInDegree.keySet()) {
            if (localInDegree.get(v) == 0) aux.add(v);
        }

        int nVertices = 0;

        // Process queue and decrement in-degrees of adjacent vertices
        while (!aux.isEmpty()) {
            V vOrigin = aux.poll();
            topSort.add(vOrigin);
            nVertices++;

            for (V vAdj : this.adjVertices(vOrigin)) {
                int updatedDegree = localInDegree.get(vAdj) - 1;
                localInDegree.put(vAdj, updatedDegree);
                if (updatedDegree == 0) aux.add(vAdj);
            }
        }

        return nVertices == this.numVertices();
    }

    /**
     * Computes the strongly connected components (SCCs) of the graph using Kosaraju's algorithm.
     *
     * @return an ArrayList where each element is a LinkedList representing one SCC
     */
    public ArrayList<LinkedList<V>> findStronglyConnectedComponents() {
        ArrayList<LinkedList<V>> sccs = new ArrayList<>();
        Stack<V> stack = new Stack<>();
        Set<V> visited = new HashSet<>();

        // Step 1: Fill stack according to finishing times in DFS
        for (V vertex : this.vertices()) {
            if (!visited.contains(vertex)) {
                fillOrderDFS(vertex, visited, stack);
            }
        }

        // Step 2: Build transpose graph
        MapGraph<V, E> transposeGraph = getTranspose();

        // Step 3: Process vertices in order defined by stack on transpose graph
        visited.clear();
        while (!stack.isEmpty()) {
            V vertex = stack.pop();
            if (!visited.contains(vertex)) {
                LinkedList<V> component = new LinkedList<>();
                dfsCollect(vertex, visited, component, transposeGraph);
                sccs.add(component);
            }
        }
        return sccs;
    }

    /**
     * Helper method for the first DFS pass of Kosaraju's algorithm.
     * Visits vertices and pushes them onto the stack after visiting all descendants.
     *
     * @param vertex vertex to start DFS from
     * @param visited set tracking visited vertices
     * @param stack stack used to collect vertices by finish time
     */
    private void fillOrderDFS(V vertex, Set<V> visited, Stack<V> stack) {
        visited.add(vertex);
        for (Edge<V, E> edge : this.outgoingEdges(vertex)) {
            V vDest = edge.getVDest();
            if (!visited.contains(vDest)) {
                fillOrderDFS(vDest, visited, stack);
            }
        }
        stack.push(vertex);
    }

    /**
     * Helper DFS used on the transpose graph to collect all vertices in the current SCC.
     *
     * @param vertex vertex to start DFS from
     * @param visited set tracking visited vertices
     * @param component linked list to collect vertices belonging to the current component
     * @param transposeGraph graph representing the transpose of the original graph
     */
    private void dfsCollect(V vertex, Set<V> visited, LinkedList<V> component, MapGraph<V, E> transposeGraph) {
        visited.add(vertex);
        component.add(vertex);
        for (Edge<V, E> edge : transposeGraph.outgoingEdges(vertex)) {
            V vDest = edge.getVDest();
            if (!visited.contains(vDest)) {
                dfsCollect(vDest, visited, component, transposeGraph);
            }
        }
    }

    /**
     * Builds and returns the transpose of this graph.
     * The returned graph is directed regardless of the original graph type,
     * since transpose is defined for directed edges.
     *
     * @return transpose graph (edges reversed)
     */
    private MapGraph<V, E> getTranspose() {
        MapGraph<V, E> gTranspose = new MapGraph<>(true);
        for (V v : this.vertices()) {
            gTranspose.addVertex(v);
        }
        for (V v : this.vertices()) {
            for (Edge<V, E> edge : this.outgoingEdges(v)) {
                // Add reversed edge
                gTranspose.addEdge(edge.getVDest(), v, edge.getWeight());
            }
        }
        return gTranspose;
    }
}
