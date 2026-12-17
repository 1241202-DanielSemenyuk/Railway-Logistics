package graph;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.*;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.*;

public class MapGraphTest {

    /** Graph instances for testing. */
    private static MapGraph<Integer, Double> directedGraph;
    private static MapGraph<Integer, Double> undirectedGraph;

    // Real values extracted from CSV files, defined as constants to avoid I/O errors.
    private static final Integer vA = 906; // Departure Station ID 1
    private static final Integer vB = 151;  // Arrival Station ID 1
    private static final Double wAB = 4.808567386516756; // Cost 1

    private static final Integer vC = 1192; // Departure Station ID 2
    private static final Integer vD = 1663; // Arrival Station ID 2
    private static final Double wCD = 1.7992056308993576; // Cost 2

    private static final Integer vE = 6; // Isolated vertex (e.g., AALST)

    /**
     * Initializes the static graph instances and populates them with vertices and edges.
     */
    @BeforeAll
    static void setup() {
        // Initialize graphs
        directedGraph = new MapGraph<>(true);
        undirectedGraph = new MapGraph<>(false);

        // Add all vertices
        List<Integer> vertices = Arrays.asList(vA, vB, vC, vD, vE);
        for (Integer v : vertices) {
            directedGraph.addVertex(v);
            undirectedGraph.addVertex(v);
        }

        // Add edges to the directed graph
        directedGraph.addEdge(vA, vB, wAB);
        directedGraph.addEdge(vC, vD, wCD);

        // Add edges to the undirected graph (automatically creates reverse edges)
        undirectedGraph.addEdge(vA, vB, wAB);
        undirectedGraph.addEdge(vC, vD, wCD);
    }

    /**
     * Tests the isDirected() method.
     */
    @Test
    void testIsDirected() {
        assertTrue(directedGraph.isDirected(), "Directed graph should return true");
        assertFalse(undirectedGraph.isDirected(), "Undirected graph should return false");
    }

    /**
     * Tests numVertices() and vertices() methods.
     */
    @Test
    void testNumVerticesAndVertices() {
        assertEquals(5, directedGraph.numVertices(), "The graph must have 5 vertices");

        ArrayList<Integer> dVertices = directedGraph.vertices();
        assertTrue(dVertices.containsAll(Arrays.asList(vA, vB, vC, vD, vE)), "The list of vertices is incorrect");
    }

    /**
     * Tests validVertex() method.
     */
    @Test
    void testValidVertex() {
        assertTrue(directedGraph.validVertex(vA), "vA should be a valid vertex");
        assertFalse(directedGraph.validVertex(99999), "99999 (non-existent) should not be valid");
        assertFalse(directedGraph.validVertex(null), "Null should not be valid");
    }

    /**
     * Tests key() and vertex(int key) methods.
     */
    @Test
    void testKeyAndVertexByKey() {
        assertEquals(2, directedGraph.key(vC), "Key should be the same as position in the list!");
        assertEquals(vA, directedGraph.vertex(directedGraph.key(vA)), "Vertex by key should return the correct one");
        assertNull(directedGraph.vertex(99999), "Vertex by non-existent key should return null");
    }

    /**
     * Tests vertex(Predicate p) method.
     */
    @Test
    void testVertexByPredicate() {
        // Predicate to find vB
        Predicate<Integer> pFindvB = v -> v.equals(vB);
        assertEquals(vB, directedGraph.vertex(pFindvB), "Should find vertex vB using the predicate");

        // Predicate that matches nothing
        Predicate<Integer> pNone = v -> v > 2000;
        assertNull(directedGraph.vertex(pNone), "Should return null if no vertex matches the predicate");
    }

    /**
     * Tests adjVertices() method.
     */
    @Test
    void testAdjVertices() {
        // Directed Graph
        Collection<Integer> dAdjA = directedGraph.adjVertices(vA);
        assertEquals(1, dAdjA.size(), "vA out-degree should be 1");
        assertTrue(dAdjA.contains(vB));

        Collection<Integer> dAdjB = directedGraph.adjVertices(vB);
        assertTrue(dAdjB.isEmpty(), "vB out-degree should be 0");

        assertNull(directedGraph.adjVertices(99999), "Invalid vertex should return null");

        // Undirected Graph
        Collection<Integer> uAdjA = undirectedGraph.adjVertices(vA);
        assertTrue(uAdjA.contains(vB));
    }

    /**
     * Tests numEdges() method.
     */
    @Test
    void testNumEdges() {
        assertEquals(2, directedGraph.numEdges(), "Directed graph should have 2 edges");
        assertEquals(2, undirectedGraph.numEdges(), "Undirected graph should have 2 conceptual edges");
    }

    /**
     * Tests edge(V vOrig, V vDest) method.
     */
    @Test
    void testEdgeByVertices() {
        // Directed
        Edge<Integer, Double> dEdgeAB = directedGraph.edge(vA, vB);
        assertNotNull(dEdgeAB, "Directed edge (A->B) should exist");
        assertNull(directedGraph.edge(vB, vA), "Reverse edge (B->A) should not exist in directed graph");

        // Undirected
        Edge<Integer, Double> uEdgeAB = undirectedGraph.edge(vA, vB);
        assertNotNull(uEdgeAB, "Edge (A->B) should exist in undirected graph");

        Edge<Integer, Double> uEdgeBA = undirectedGraph.edge(vB, vA);
        assertNotNull(uEdgeBA, "Reverse edge (B->A) should exist in undirected graph");

        assertNull(directedGraph.edge(vA, vE), "Non-existent edge (A->E) should return null");
    }

    /**
     * Tests edge(int vOrigKey, int vDestKey) method.
     * FIX: Uses the (int) cast to resolve the ambiguity.
     */
    @Test
    void testEdgeByKeys() {
        // Directed
        // Explicit (int) cast is necessary to resolve ambiguity between edge(int, int) and edge(Integer, Integer)
        Edge<Integer, Double> dEdgeAB = directedGraph.edge((int)vA.hashCode(), (int)vB.hashCode());
        assertNotNull(dEdgeAB, "Directed edge (A->B) by keys should exist");
        assertEquals(wAB, dEdgeAB.getWeight(), 0.00001);

        // Test non-existent key
        assertNull(directedGraph.edge((int)vA.hashCode(), 99999), "Edge with invalid key should return null");
    }

    /**
     * Tests outDegree() method.
     */
    @Test
    void testOutDegree() {
        // Directed
        assertEquals(1, directedGraph.outDegree(vA), "vA out-degree should be 1");
        assertEquals(0, directedGraph.outDegree(vB), "vB out-degree should be 0");
        assertEquals(-1, directedGraph.outDegree(99999), "Invalid vertex should return -1");

        // Undirected
        assertEquals(1, undirectedGraph.outDegree(vA), "vA out-degree should be 1");
    }

    /**
     * Tests inDegree() method.
     */
    @Test
    void testInDegree() {
        // Directed
        assertEquals(0, directedGraph.inDegree(vA), "vA in-degree should be 0");
        assertEquals(1, directedGraph.inDegree(vB), "vB in-degree should be 1");
        assertEquals(-1, directedGraph.inDegree(99999), "Invalid vertex should return -1");

        // Undirected
        assertEquals(1, undirectedGraph.inDegree(vA), "vA in-degree should be 1");
    }

    /**
     * Tests outgoingEdges() method.
     */
    @Test
    void testOutgoingEdges() {
        // Directed
        Collection<Edge<Integer, Double>> dOutA = directedGraph.outgoingEdges(vA);
        assertEquals(1, dOutA.size(), "vA should have 1 outgoing edge");
        assertEquals(vB, dOutA.iterator().next().getVDest());

        assertNull(directedGraph.outgoingEdges(99999), "Invalid vertex should return null");
    }

    /**
     * Tests incomingEdges() method.
     */
    @Test
    void testIncomingEdges() {
        // Directed
        Collection<Edge<Integer, Double>> dInA = directedGraph.incomingEdges(vA);
        assertTrue(dInA.isEmpty(), "vA should have 0 incoming edges");

        Collection<Edge<Integer, Double>> dInB = directedGraph.incomingEdges(vB);
        assertEquals(1, dInB.size(), "vB should have 1 incoming edge");
        assertEquals(vA, dInB.iterator().next().getVOrig());
    }

    /**
     * Tests addVertex() method.
     */
    @Test
    void testAddVertex() {
        MapGraph<Integer, Double> g = new MapGraph<>(true);
        Integer newStationId = 8;
        assertTrue(g.addVertex(newStationId), "Should successfully add a new vertex");
        assertFalse(g.addVertex(newStationId), "Should fail to add an existing vertex");
        assertEquals(1, g.numVertices());
    }

    /**
     * Tests addEdge() method.
     */
    @Test
    void testAddEdge() {
        // Directed
        MapGraph<Integer, Double> d = new MapGraph<>(true);
        d.addVertex(vA);
        d.addVertex(vB);

        assertTrue(d.addEdge(vA, vB, wAB), "Should successfully add directed edge (vA->vB)");
        assertFalse(d.addEdge(vA, vB, wAB * 2), "Should fail to add duplicate edge");
        assertEquals(1, d.numEdges());

        // Undirected
        MapGraph<Integer, Double> u = new MapGraph<>(false);
        u.addVertex(vC);
        u.addVertex(vD);
        assertTrue(u.addEdge(vC, vD, wCD), "Should successfully add undirected edge (vC<->vD)");
        assertFalse(u.addEdge(vD, vC, wCD * 3), "Should fail to explicitly add the reverse edge");
        assertEquals(1, u.numEdges());
    }

    /**
     * Tests removeVertex() method.
     */
    @Test
    void testRemoveVertex() {
        MapGraph<Integer, Double> g = directedGraph.clone();
        int initialEdges = g.numEdges();

        // Remove a connected vertex (vA)
        assertTrue(g.removeVertex(vA), "Should successfully remove vA");
        assertEquals(4, g.numVertices(), "Number of vertices should decrease");
        assertEquals(initialEdges - 1, g.numEdges(), "Number of edges should decrease");
        assertNull(g.edge(vA, vB), "Edge (A->B) should be removed");

        // Remove an isolated vertex (vE)
        assertTrue(g.removeVertex(vE), "Should remove isolated vertex vE");
        assertEquals(3, g.numVertices());

        assertFalse(g.removeVertex(99999), "Should fail to remove non-existent vertex");
    }

    /**
     * Tests removeEdge() method.
     */
    @Test
    void testRemoveEdge() {
        // Directed
        MapGraph<Integer, Double> d = directedGraph.clone();
        assertTrue(d.removeEdge(vA, vB), "Should successfully remove directed edge (A->B)");
        assertFalse(d.removeEdge(vB, vA), "Should fail to remove non-existent reverse edge");
        assertEquals(1, d.numEdges());

        // Undirected
        MapGraph<Integer, Double> u = undirectedGraph.clone();
        assertTrue(u.removeEdge(vA, vB), "Should successfully remove undirected edge (A<->B)");
        assertEquals(1, u.numEdges(), "Conceptual edge count should decrease to 1");
        assertNull(u.edge(vA, vB), "Internal edge (A->B) should be null");
        assertNull(u.edge(vB, vA), "Internal edge (B->A) should also be null");
    }

    /**
     * Tests the clone() method.
     */
    @Test
    void testClone() {
        MapGraph<Integer, Double> original = directedGraph;
        MapGraph<Integer, Double> clone = original.clone();

        // Check for independence (different object instances)
        assertNotSame(original, clone, "Clone should be a different object instance");

        // Check content equality
        assertEquals(original.numVertices(), clone.numVertices(), "Clone should have the same number of vertices");

        // Check independence by modifying the clone
        clone.addVertex(99999);
        assertNotEquals(original.numVertices(), clone.numVertices(), "Modifying the clone should not affect the original");
    }

    void testTopologicalSortAcyclic() {

        MapGraph<String, Integer> graph = new MapGraph<>(true);

        // Criar um grafo simples acíclico
        graph.addVertex("A");
        graph.addVertex("B");
        graph.addVertex("C");
        graph.addEdge("A", "B",1);
        graph.addEdge("B", "C",1);

        List<String> topSort = new ArrayList<>();
        boolean result = graph.topologicalSort(topSort);

        assertTrue(result, "Topological sort should succeed for acyclic graph");
        assertEquals(3, topSort.size(), "Topological sort should include all vertices");

        // Verificar ordem válida: A antes de B, B antes de C
        assertTrue(topSort.indexOf("A") < topSort.indexOf("B"));
        assertTrue(topSort.indexOf("B") < topSort.indexOf("C"));
    }

    @Test
    void testTopologicalSortWithCycle() {

        MapGraph<String, Integer> graph = new MapGraph<>(true);

        // Criar um grafo com ciclo: A -> B -> C -> A
        graph.addVertex("A");
        graph.addVertex("B");
        graph.addVertex("C");
        graph.addEdge("A", "B",1);
        graph.addEdge("B", "C",1);
        graph.addEdge("C", "A",1);

        List<String> topSort = new ArrayList<>();
        boolean result = graph.topologicalSort(topSort);

        assertFalse(result, "Topological sort should fail for cyclic graph");
        // Para grafos com ciclos, topSort deve estar incompleto
        assertTrue(topSort.size() < graph.numVertices());
    }

    @Test
    void testTopologicalSortMultipleZeroInDegree() {

        MapGraph<String, Integer> graph = new MapGraph<>(true);

        // Grafo com múltiplos vértices sem dependências iniciais
        graph.addVertex("X");
        graph.addVertex("Y");
        graph.addVertex("Z");
        graph.addEdge("X", "Z",1);
        graph.addEdge("Y", "Z",1);

        List<String> topSort = new ArrayList<>();
        boolean result = graph.topologicalSort(topSort);

        assertTrue(result);
        assertEquals(3, topSort.size());
        // Z deve vir depois de X e Y
        assertTrue(topSort.indexOf("X") < topSort.indexOf("Z"));
        assertTrue(topSort.indexOf("Y") < topSort.indexOf("Z"));
    }

    @Test
    void testTopologicalSortDisconnectedGraph() {
        MapGraph<String, Integer> graph = new MapGraph<>(true);

        // Componente 1: A -> B
        graph.addVertex("A");
        graph.addVertex("B");
        graph.addEdge("A", "B", 1);

        // Componente 2: C -> D
        graph.addVertex("C");
        graph.addVertex("D");
        graph.addEdge("C", "D", 1);

        List<String> topSort = new ArrayList<>();
        boolean result = graph.topologicalSort(topSort);

        assertTrue(result);
        assertEquals(4, topSort.size());
        assertTrue(topSort.indexOf("A") < topSort.indexOf("B"));
        assertTrue(topSort.indexOf("C") < topSort.indexOf("D"));
    }

    @Test
    void testTopologicalSortDiamond() {
        MapGraph<String, Integer> graph = new MapGraph<>(true);

        // A -> B, A -> C, B -> D, C -> D
        graph.addVertex("A"); graph.addVertex("B");
        graph.addVertex("C"); graph.addVertex("D");
        graph.addEdge("A", "B", 1);
        graph.addEdge("A", "C", 1);
        graph.addEdge("B", "D", 1);
        graph.addEdge("C", "D", 1);

        List<String> topSort = new ArrayList<>();
        boolean result = graph.topologicalSort(topSort);

        assertTrue(result);
        assertEquals(4, topSort.size());
        // A deve ser o primeiro, D deve ser o último
        assertEquals("A", topSort.get(0));
        assertEquals("D", topSort.get(3));
    }

    @Test
    void testTopologicalSortEmptyAndSingle() {
        // Caso 1: Grafo Vazio
        MapGraph<String, Integer> emptyGraph = new MapGraph<>(true);
        List<String> resEmpty = new ArrayList<>();
        assertTrue(emptyGraph.topologicalSort(resEmpty));
        assertTrue(resEmpty.isEmpty());

        // Caso 2: Apenas um nó
        MapGraph<String, Integer> singleGraph = new MapGraph<>(true);
        singleGraph.addVertex("Solo");
        List<String> resSingle = new ArrayList<>();
        assertTrue(singleGraph.topologicalSort(resSingle));
        assertEquals(1, resSingle.size());
        assertEquals("Solo", resSingle.get(0));
    }

    @Test
    void testTopologicalSortSelfLoop() {
        MapGraph<String, Integer> graph = new MapGraph<>(true);

        graph.addVertex("A");
        graph.addEdge("A", "A", 1); // Ciclo em si mesmo

        List<String> topSort = new ArrayList<>();
        boolean result = graph.topologicalSort(topSort);

        assertFalse(result, "Should fail due to self-loop cycle");
    }

    @Test
    void testTopologicalSortCycleInSecondaryComponent() {
        MapGraph<String, Integer> graph = new MapGraph<>(true);

        // Componente Linear (OK)
        graph.addVertex("A"); graph.addVertex("B");
        graph.addEdge("A", "B", 1);

        // Componente Cíclica (Erro)
        graph.addVertex("C"); graph.addVertex("D");
        graph.addEdge("C", "D", 1);
        graph.addEdge("D", "C", 1);

        List<String> topSort = new ArrayList<>();
        boolean result = graph.topologicalSort(topSort);

        assertFalse(result, "Should fail because one component has a cycle");
    }

    @Test
    void testTopologicalSortTree() {
        MapGraph<String, Integer> graph = new MapGraph<>(true);

        // Estrutura: Raiz -> [Filho1, Filho2 -> Neto1]
        graph.addVertex("Raiz");
        graph.addVertex("F1");
        graph.addVertex("F2");
        graph.addVertex("N1");

        graph.addEdge("Raiz", "F1", 1);
        graph.addEdge("Raiz", "F2", 1);
        graph.addEdge("F2", "N1", 1);

        List<String> topSort = new ArrayList<>();
        boolean result = graph.topologicalSort(topSort);

        assertTrue(result);
        assertTrue(topSort.indexOf("Raiz") < topSort.indexOf("F1"));
        assertTrue(topSort.indexOf("Raiz") < topSort.indexOf("F2"));
        assertTrue(topSort.indexOf("F2") < topSort.indexOf("N1"));
    }

    @Test
    void testTopologicalSortCompleteDAG() {
        MapGraph<Integer, Integer> graph = new MapGraph<>(true);
        int numNodes = 5;

        for (int i = 0; i < numNodes; i++) graph.addVertex(i);

        // Criar arestas de i para todos os j > i
        for (int i = 0; i < numNodes; i++) {
            for (int j = i + 1; j < numNodes; j++) {
                graph.addEdge(i, j, 1);
            }
        }

        List<Integer> topSort = new ArrayList<>();
        boolean result = graph.topologicalSort(topSort);

        assertTrue(result);
        assertEquals(numNodes, topSort.size());

        for (int i = 0; i < numNodes; i++) {
            assertEquals(i, topSort.get(i));
        }
    }

    @Test
    public void testAcyclicGraph() {
        MapGraph<String, Integer> graph = new MapGraph<>(true);
        graph.addVertex("A");
        graph.addVertex("B");
        graph.addVertex("C");

        graph.addEdge("A", "B", 1);
        graph.addEdge("B", "C", 1);

        ArrayList<LinkedList<String>> sccs = graph.findStronglyConnectedComponents();

        // In acyclic graph, each vertex is its own SCC
        assertEquals(3, sccs.size());

        Set<String> allVertices = new HashSet<>();
        for (LinkedList<String> comp : sccs) {
            assertEquals(1, comp.size());
            allVertices.add(comp.get(0));
        }

        assertTrue(allVertices.containsAll(Arrays.asList("A", "B", "C")));
    }

    @Test
    public void testSingleCycle() {
        MapGraph<String, Integer> graph = new MapGraph<>(true);
        graph.addVertex("A");
        graph.addVertex("B");
        graph.addVertex("C");

        graph.addEdge("A", "B", 1);
        graph.addEdge("B", "C", 1);
        graph.addEdge("C", "A", 1); // cycle

        ArrayList<LinkedList<String>> sccs = graph.findStronglyConnectedComponents();

        // There should be one SCC with all three vertices
        boolean foundCycle = false;
        for (LinkedList<String> comp : sccs) {
            if (comp.containsAll(Arrays.asList("A", "B", "C"))) {
                foundCycle = true;
                assertEquals(3, comp.size());
            }
        }
        assertTrue(foundCycle);
    }

    @Test
    public void testMultipleCycles() {
        MapGraph<String, Integer> graph = new MapGraph<>(true);
        graph.addVertex("A");
        graph.addVertex("B");
        graph.addVertex("C");
        graph.addVertex("D");
        graph.addVertex("E");

        // Cycle 1: A -> B -> A
        graph.addEdge("A", "B", 1);
        graph.addEdge("B", "A", 1);

        // Cycle 2: C -> D -> E -> C
        graph.addEdge("C", "D", 1);
        graph.addEdge("D", "E", 1);
        graph.addEdge("E", "C", 1);

        ArrayList<LinkedList<String>> sccs = graph.findStronglyConnectedComponents();

        int cyclesFound = 0;
        for (LinkedList<String> comp : sccs) {
            if (comp.size() > 1) {
                cyclesFound++;
            }
        }

        assertEquals(2, cyclesFound);
    }

    @Test
    public void testSelfLoop() {
        MapGraph<String, Integer> graph = new MapGraph<>(true);
        graph.addVertex("A");
        graph.addEdge("A", "A", 1); // self-loop

        ArrayList<LinkedList<String>> sccs = graph.findStronglyConnectedComponents();

        assertEquals(1, sccs.size());
        assertEquals(1, sccs.get(0).size());
        assertEquals("A", sccs.get(0).get(0));
    }

    @Test
    public void testDisconnectedGraph() {
        MapGraph<String, Integer> graph = new MapGraph<>(true);
        graph.addVertex("A");
        graph.addVertex("B");
        graph.addVertex("C");

        ArrayList<LinkedList<String>> sccs = graph.findStronglyConnectedComponents();

        assertEquals(3, sccs.size());
        Set<String> allVertices = new HashSet<>();
        for (LinkedList<String> comp : sccs) {
            allVertices.add(comp.get(0));
        }
        assertTrue(allVertices.containsAll(Arrays.asList("A", "B", "C")));
    }

    /**
     * Tests an empty graph to ensure the algorithm handles it gracefully
     * without throwing exceptions.
     */
    @Test
    public void testEmptyGraph() {
        MapGraph<String, Integer> graph = new MapGraph<>(true);

        ArrayList<LinkedList<String>> sccs = graph.findStronglyConnectedComponents();

        assertTrue(sccs.isEmpty());
    }

    /**
     * Tests a graph with a single vertex and no edges.
     * It should be returned as a single SCC of size 1.
     */
    @Test
    public void testSingleVertexNoEdges() {
        MapGraph<String, Integer> graph = new MapGraph<>(true);
        graph.addVertex("A");

        ArrayList<LinkedList<String>> sccs = graph.findStronglyConnectedComponents();

        assertEquals(1, sccs.size());
        assertEquals("A", sccs.get(0).get(0));
    }

    /**
     * Tests two separate Strongly Connected Components linked by a one-way "bridge".
     * Structure: (A <-> B) ---> (C <-> D)
     * Expected: Two separate SCCs: {A, B} and {C, D}.
     * The algorithm must NOT merge them despite the edge from B to C.
     */
    @Test
    public void testConnectedSCCsWithBridge() {
        MapGraph<String, Integer> graph = new MapGraph<>(true);
        graph.addVertex("A");
        graph.addVertex("B");
        graph.addVertex("C");
        graph.addVertex("D");

        // SCC 1: A <-> B
        graph.addEdge("A", "B", 1);
        graph.addEdge("B", "A", 1);

        // SCC 2: C <-> D
        graph.addEdge("C", "D", 1);
        graph.addEdge("D", "C", 1);

        // Bridge: B -> C (One way)
        graph.addEdge("B", "C", 1);

        ArrayList<LinkedList<String>> sccs = graph.findStronglyConnectedComponents();

        assertEquals( 2, sccs.size());

        // Validate contents
        boolean foundAB = false;
        boolean foundCD = false;

        for (LinkedList<String> comp : sccs) {
            if (comp.size() == 2 && comp.contains("A") && comp.contains("B")) {
                foundAB = true;
            } else if (comp.size() == 2 && comp.contains("C") && comp.contains("D")) {
                foundCD = true;
            }
        }

        assertTrue( foundAB);
        assertTrue(foundCD);
    }

    /**
     * Tests a large cycle with internal shortcuts.
     * Structure: A -> B -> C -> A (Outer loop), plus A -> C (Shortcut).
     * Since they are all part of a larger cycle, they should remain one single SCC.
     */
    @Test
    public void testCycleWithInternalShortcuts() {
        MapGraph<String, Integer> graph = new MapGraph<>(true);
        graph.addVertex("A");
        graph.addVertex("B");
        graph.addVertex("C");

        // Outer Cycle
        graph.addEdge("A", "B", 1);
        graph.addEdge("B", "C", 1);
        graph.addEdge("C", "A", 1);

        // Internal shortcut
        graph.addEdge("A", "C", 1);

        ArrayList<LinkedList<String>> sccs = graph.findStronglyConnectedComponents();

        assertEquals( 1, sccs.size());
        assertEquals(3, sccs.get(0).size());
    }

    /**
     * Tests a "Hub" or "Star" structure where one node connects to many,
     * but there are no cycles.
     * Structure: B->A, C->A, A->D, A->E
     * Expected: 5 SCCs (Every node is its own component).
     */
    @Test
    public void testStarGraphNoCycles() {
        MapGraph<String, Integer> graph = new MapGraph<>(true);
        graph.addVertex("A"); // Center
        graph.addVertex("B");
        graph.addVertex("C");
        graph.addVertex("D");
        graph.addVertex("E");

        // Incoming to A
        graph.addEdge("B", "A", 1);
        graph.addEdge("C", "A", 1);

        // Outgoing from A
        graph.addEdge("A", "D", 1);
        graph.addEdge("A", "E", 1);

        ArrayList<LinkedList<String>> sccs = graph.findStronglyConnectedComponents();

        assertEquals(5, sccs.size());
    }

    /**
     * Tests a complex mixed scenario.
     * Structure:
     * SCC1 {A, B} (Cycle) -> leads to -> SCC2 {C} (Single) -> leads to -> SCC3 {D, E, F} (Cycle)
     */
    @Test
    public void testComplexMixedStructure() {
        MapGraph<String, Integer> graph = new MapGraph<>(true);
        String[] vertices = {"A", "B", "C", "D", "E", "F"};
        for(String v : vertices) graph.addVertex(v);

        // SCC 1: {A, B}
        graph.addEdge("A", "B", 1);
        graph.addEdge("B", "A", 1);

        // SCC 2: {C} acts as a bridge node
        graph.addEdge("B", "C", 1);

        // SCC 3: {D, E, F}
        graph.addEdge("C", "D", 1); // Connection to SCC3
        graph.addEdge("D", "E", 1);
        graph.addEdge("E", "F", 1);
        graph.addEdge("F", "D", 1);

        ArrayList<LinkedList<String>> sccs = graph.findStronglyConnectedComponents();

        assertEquals( 3, sccs.size());

        int size2 = 0; // Should be {A, B}
        int size1 = 0; // Should be {C}
        int size3 = 0; // Should be {D, E, F}

        for (LinkedList<String> comp : sccs) {
            if (comp.size() == 2) size2++;
            if (comp.size() == 1) size1++;
            if (comp.size() == 3) size3++;
        }

        assertEquals( 1, size2);
        assertEquals(1, size1);
        assertEquals(1, size3);
    }
}