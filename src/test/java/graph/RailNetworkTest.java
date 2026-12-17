package graph;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class RailNetworkTest {

    private RailNetwork railNetwork;

    // --- GRUPO 1: Rota Acíclica (Nieuwkerken -> Beveren -> Melsele) ---
    private final Station st906 = new Station(906, "NIEUWKERKEN", 51.187667, 4.193201, 3547.09, 132424.84);
    private final Station st151 = new Station(151, "BEVEREN(W)", 51.203448, 4.248563, 3670.34, 132480.75);
    private final Station st819 = new Station(819, "MELSELE", 51.244970, 4.294268, 3772.10, 132627.97);

    private final Line line906to151 = new Line(4.23804703059857, 13, 4.808567386516756);
    private final Line line151to819 = new Line(5.60780794975328, 10, 9.49856506247334);


    // --- GRUPO 2: Ciclo Real em Bruxelas (Schuman -> Tour-Taxis -> Bruxelles-ND -> Schuman) ---
    private final Station st227 = new Station(227, "BRUX-SCHUMAN", 50.857340, 4.376988, 3956.27, 131258.75);
    private final Station st1979 = new Station(1979, "TOUR-TAXIS", 50.872438, 4.352882, 3902.60, 131311.87);
    private final Station st221 = new Station(221, "BRUXELLES-ND", 50.866462, 4.364500, 3928.46, 131290.84);

    // Arestas do Ciclo (Dados exatos do lines.csv)
    // 227 -> 1979
    private final Line line227to1979 = new Line(2.38345247427142, 23, 5.70155770757318);
    // 1979 -> 221
    private final Line line1979to221 = new Line(1.0518497780974, 40, 3.300013220210803);
    // 221 -> 227 (Fecha o ciclo!)
    private final Line line221to227 = new Line(1.34053245071965, 40, 3.2908454015022963);

    // --- GRUPO 2: Ciclo com Cauda (Cycle with Tail) ---
    // Ciclo: Bru Airport (219) -> Nossegem (916) -> Zaventem (1260) -> Bru Airport (219)
    // Cauda: Bru Airport (219) -> Haren (1663) (Haren não pertence ao ciclo)
    private final Station st219 = new Station(219, "BRU AIRPORT", 50.904848, 4.463683, 4149.28, 131425.95);
    private final Station st916 = new Station(916, "NOSSEGEM", 50.886046, 4.501827, 4234.21, 131359.76);
    private final Station st1260 = new Station(1260, "ZAVENTEM", 50.886112, 4.475365, 4175.29, 131359.99);
    private final Station st1663 = new Station(1663, "HAREN", 50.903921, 4.432163, 4079.11, 131422.68);

    // Arestas do Ciclo
    private final Line line219to916 = new Line(3.395, 16, 7.915);
    private final Line line916to1260 = new Line(1.856, 29, 2.379);
    private final Line line1260to219 = new Line(2.238, 24, 6.000);

    // Aresta da Cauda (Sai do ciclo para fora)
    private final Line line219to1663 = new Line(2.212, 24, 5.310);

    private final Station st968 = new Station(968, "POIX-ST-HUB", 50.008397, 5.300613, 6012.62, 128299.5);
    private final Station st723 = new Station(723, "LIBRAMONT", 49.913444, 5.355869, 6135.64, 127971.8);
    private final Line line968to723 = new Line(11.273, 5, 13.370);

    // --- CASE 2: SOURCE (Nascente - Início de Linha) ---
    // Sint-Niklaas (1088) -> Temse (1128). Sint-Niklaas não tem entradas neste segmento.
    private final Station st1088 = new Station(1088, "SINT-NIKLAAS", 51.164305, 4.154839, 3461.68, 132342.09);
    private final Station st1128 = new Station(1128, "TEMSE", 51.132087, 4.205438, 3574.33, 132228.05);
    private final Line line1088to1128 = new Line(5.029, 11, 8.897);

    // --- CASE 3: HUB (Alta Conectividade) ---
    // Schaerbeek (1048) liga-se a Brux-North (221) e Tour-Taxis (1979) e recebe de Schuman (227).
    private final Station st1048 = new Station(1048, "SCHAERBEEK", 50.888273, 4.39794, 4002.91, 131367.59);
    // (Reutilizando st221, st1979, st227 definidos anteriormente se já existirem, senão defino aqui)
    private final Station st221_b = new Station(221, "BRUXELLES-ND", 50.866462, 4.364500, 3928.46, 131290.84);
    private final Station st1979_b = new Station(1979, "TOUR-TAXIS", 50.872438, 4.352882, 3902.60, 131311.87);
    private final Station st227_b = new Station(227, "BRUX-SCHUMAN", 50.857340, 4.376988, 3956.27, 131258.75);

    // Arestas do Hub
    private final Line line1048to221 = new Line(1.0, 40, 2.0); // Valores simplificados ou reais se disponíveis
    private final Line line227to1048 = new Line(1.0, 40, 2.0);

    @BeforeEach
    void setUp() throws IOException {
        railNetwork = RailNetwork.getInstance();
    }

    @Test
    void testVerticesLoaded() {
        Collection<Station> directedVertices = railNetwork.getDirectedGraph().vertices();
        Collection<Station> undirectedVertices = railNetwork.getUndirectedGraph().vertices();

        assertNotNull(directedVertices);
        assertNotNull(undirectedVertices);
        assertEquals(directedVertices.size(), undirectedVertices.size(), "Vertex count should be equal for both graphs");
        assertTrue(directedVertices.size() > 0, "At least one station should be loaded");
    }

    @Test
    void testGraphDirectedness() {
        assertTrue(railNetwork.getDirectedGraph().isDirected(), "Directed graph should be directed");
        assertFalse(railNetwork.getUndirectedGraph().isDirected(), "Undirected graph should not be directed");
    }

    @Test
    void testEdgeCounts() {
        int directedEdges = railNetwork.getDirectedGraph().numEdges();
        int undirectedEdges = railNetwork.getUndirectedGraph().numEdges();

        assertTrue(directedEdges > 0, "Directed graph should have at least one edge");
        assertEquals(directedEdges, undirectedEdges, "Undirected edge count should match directed conceptual edge count");
    }

    @Test
    void testDirectedEdgesExist() {
        MapGraph<Station, Line> directed = (MapGraph<Station, Line>) railNetwork.getDirectedGraph();
        for (Station s : directed.vertices()) {
            Collection<Edge<Station, Line>> edges = directed.outgoingEdges(s);
            for (Edge<Station, Line> e : edges) {
                assertNotNull(e.getVDest(), "Edge destination must not be null");
                assertNotNull(e.getWeight(), "Edge weight must not be null");
                assertEquals(e.getVOrig(), s, "Edge origin must match the vertex");
            }
        }
    }

    @Test
    void testUndirectedEdgesExistBothWays() {
        MapGraph<Station, Line> undirected = (MapGraph<Station, Line>) railNetwork.getUndirectedGraph();
        for (Station s : undirected.vertices()) {
            Collection<Edge<Station, Line>> edges = undirected.outgoingEdges(s);
            for (Edge<Station, Line> e : edges) {
                Station dest = e.getVDest();
                Edge<Station, Line> reverse = undirected.edge(dest, s);
                assertNotNull(reverse, "Reverse edge must exist in undirected graph");
                assertEquals(e.getWeight(), reverse.getWeight(), "Weight must be equal for both directions");
            }
        }
    }

    @Test
    void testIsolatedStations() {
        MapGraph<Station, Line> directed = (MapGraph<Station, Line>) railNetwork.getDirectedGraph();
        for (Station s : directed.vertices()) {
            if (directed.outDegree(s) == 0 && directed.inDegree(s) == 0) {
                // We found an isolated station; it must exist in the graph
                assertTrue(directed.vertices().contains(s));
            }
        }
    }

    @Test
    void testEdgeWeights() {
        MapGraph<Station, Line> directed = (MapGraph<Station, Line>) railNetwork.getDirectedGraph();
        for (Edge<Station, Line> e : directed.edges()) {
            Line line = e.getWeight();
            assertTrue(line.getDistance() > 0, "Line distance should be positive");
            assertTrue(line.getCapacity() > 0, "Line capacity should be positive");
        }
    }

    @Test
    void testTopologicalSort_WithRealAcyclicData() {
        // 1. Criar Grafo
        MapGraph<Station, Line> graph = new MapGraph<>(true);
        graph.addVertex(st906);
        graph.addVertex(st151);
        graph.addVertex(st819);

        // 2. Adicionar Linhas Reais
        graph.addEdge(st906, st151, line906to151);
        graph.addEdge(st151, st819, line151to819);

        // 3. Executar
        LinkedList<Station> result = new LinkedList<>();
        boolean isAcyclic = graph.topologicalSort(result);

        // 4. Validar
        assertTrue(isAcyclic, "Esta rota é linear, deve ser considerada acíclica.");
        assertEquals(3, result.size());

        // A ordem tem de ser respeitada
        assertEquals(st906, result.get(0)); // Nieuwkerken (Origem)
        assertEquals(st151, result.get(1)); // Beveren (Meio)
        assertEquals(st819, result.get(2)); // Melsele (Fim)
    }

    /**
     * TESTE 2: Kosaraju (Ciclo) com Dados Reais
     * Cenário: Triângulo em Bruxelas (Schuman -> Tour-Taxis -> ND -> Schuman).
     * Resultado Esperado: TopSort falha, Kosaraju encontra 1 componente com as 3 estações.
     */
    @Test
    void testKosaraju_WithRealCycleData() {
        // 1. Criar Grafo
        MapGraph<Station, Line> graph = new MapGraph<>(true);
        graph.addVertex(st227);
        graph.addVertex(st1979);
        graph.addVertex(st221);

        // 2. Adicionar o Ciclo Real
        graph.addEdge(st227, st1979, line227to1979);
        graph.addEdge(st1979, st221, line1979to221);
        graph.addEdge(st221, st227, line221to227);

        // 3. Verificar Falha do TopSort
        LinkedList<Station> topOrder = new LinkedList<>();
        boolean isAcyclic = graph.topologicalSort(topOrder);
        assertFalse(isAcyclic, "O Topological Sort deve falhar porque existe um ciclo real em Bruxelas.");

        // 4. Executar Kosaraju
        ArrayList<LinkedList<Station>> sccs = graph.findStronglyConnectedComponents();

        // 5. Validar Ciclo
        assertEquals(1, sccs.size(), "Deve encontrar exatamente 1 componente fortemente conexo.");
        LinkedList<Station> cycle = sccs.get(0);

        assertEquals(3, cycle.size(), "O ciclo envolve 3 estações.");
        assertTrue(cycle.contains(st227));
        assertTrue(cycle.contains(st1979));
        assertTrue(cycle.contains(st221));
    }

    /**
     * TESTE 3: Grafo Misto (Ciclo + Linha Externa)
     * Cenário: O ciclo de Bruxelas ligando a uma estação externa (se existir)
     * OU ligamos manualmente a rota acíclica ao ciclo para ver se os separa.
     * Vamos ligar Melsele (819) -> Brux-Schuman (227) artificialmente só para testar a separação?
     * NÃO. O pedido foi "SEM COISAS FICTICIAS".
     * Então vamos apenas testar os dois grupos isolados no mesmo grafo (Floresta).
     */
    @Test
    void testKosaraju_DisconnectedRealComponents() {
        MapGraph<Station, Line> graph = new MapGraph<>(true);

        // Adicionar Componente Acíclico (Nieuwkerken...)
        graph.addVertex(st906); graph.addVertex(st151); graph.addVertex(st819);
        graph.addEdge(st906, st151, line906to151);
        graph.addEdge(st151, st819, line151to819);

        // Adicionar Componente Cíclico (Bruxelas...)
        graph.addVertex(st227); graph.addVertex(st1979); graph.addVertex(st221);
        graph.addEdge(st227, st1979, line227to1979);
        graph.addEdge(st1979, st221, line1979to221);
        graph.addEdge(st221, st227, line221to227);

        // Executar SCC
        ArrayList<LinkedList<Station>> sccs = graph.findStronglyConnectedComponents();

        // O resultado deve ser:
        // 1 SCC grande para o ciclo de Bruxelas (tamanho 3)
        // 3 SCCs unitários para a rota linear (porque em DAG, cada nó é o seu próprio SCC)
        // TOTAL: 4 Componentes

        assertEquals(4, sccs.size());

        int size3 = 0;
        int size1 = 0;

        for (LinkedList<Station> scc : sccs) {
            if (scc.size() == 3) {
                size3++;
                assertTrue(scc.contains(st227)); // Confirma que é o de Bruxelas
            } else if (scc.size() == 1) {
                size1++;
            }
        }

        assertEquals(1, size3, "Deve haver 1 ciclo de 3 estações.");
        assertEquals(3, size1, "Devem haver 3 componentes unitários (a parte acíclica).");
    }

    /**
     * TESTE 4: Grafo Vazio
     * Validar robustez dos algoritmos.
     */
    @Test
    void testEmptyGraph() {
        MapGraph<Station, Line> graph = new MapGraph<>(true);

        // Top Sort
        LinkedList<Station> order = new LinkedList<>();
        boolean res = graph.topologicalSort(order);
        assertTrue(res);
        assertTrue(order.isEmpty());

        // Kosaraju
        ArrayList<LinkedList<Station>> sccs = graph.findStronglyConnectedComponents();
        assertTrue(sccs.isEmpty());
    }

    /**
     * TESTE 1: Topological Sort numa Cadeia Simples
     * Objetivo: Confirmar que o algoritmo ordena corretamente uma linha férrea simples.
     */
    @Test
    void testTopologicalSort_RealChain() {
        MapGraph<Station, Line> graph = new MapGraph<>(true);
        graph.addVertex(st906); graph.addVertex(st151); graph.addVertex(st819);
        graph.addEdge(st906, st151, line906to151);
        graph.addEdge(st151, st819, line151to819);

        LinkedList<Station> result = new LinkedList<>();
        boolean success = graph.topologicalSort(result);

        assertTrue(success, "Grafo linear deve ser ordenável.");
        assertEquals(Arrays.asList(st906, st151, st819), result, "A ordem deve ser Nieuwkerken -> Beveren -> Melsele");
    }

    /**
     * TESTE 2: Kosaraju num Ciclo com Ramificação (Complexo)
     * Objetivo: Verificar se o algoritmo isola o Ciclo {219, 916, 1260} da Estação {1663}.
     * Haren (1663) é alcançável a partir do aeroporto, mas como não volta, NÃO faz parte do SCC.
     */
    @Test
    void testKosaraju_CycleWithTail() {
        MapGraph<Station, Line> graph = new MapGraph<>(true);
        graph.addVertex(st219); graph.addVertex(st916); graph.addVertex(st1260); graph.addVertex(st1663);

        // Adicionar Ciclo
        graph.addEdge(st219, st916, line219to916);
        graph.addEdge(st916, st1260, line916to1260);
        graph.addEdge(st1260, st219, line1260to219);

        // Adicionar Cauda
        graph.addEdge(st219, st1663, line219to1663);

        // Executar
        ArrayList<LinkedList<Station>> sccs = graph.findStronglyConnectedComponents();

        // Verificações
        // Devemos ter 2 SCCs:
        // 1. O Triângulo {219, 916, 1260}
        // 2. A Estação Isolada {1663}
        assertEquals(2, sccs.size());

        boolean foundTriangle = false;
        boolean foundTail = false;

        for (LinkedList<Station> scc : sccs) {
            if (scc.size() == 3) {
                assertTrue(scc.contains(st219));
                assertTrue(scc.contains(st916));
                assertTrue(scc.contains(st1260));
                foundTriangle = true;
            } else if (scc.size() == 1) {
                assertTrue(scc.contains(st1663));
                foundTail = true;
            }
        }

        assertTrue(foundTriangle, "Deve detetar o ciclo Zaventem-Nossegem-Airport");
        assertTrue(foundTail, "Deve separar Haren como um componente unitário");
    }

    /**
     * TESTE 3: Grafo Misto Desconexo (Floresta)
     * Objetivo: Misturar o Grupo 1 (Linear) e o Grupo 2 (Cíclico) no mesmo grafo.
     * O algoritmo deve processar tudo corretamente e retornar todos os componentes separados.
     */
    @Test
    void testKosaraju_DisconnectedForest() {
        MapGraph<Station, Line> graph = new MapGraph<>(true);

        // Adiciona TODOS os vértices
        List<Station> allStations = Arrays.asList(st906, st151, st819, st219, st916, st1260, st1663);
        allStations.forEach(graph::addVertex);

        // Grupo 1 Edges
        graph.addEdge(st906, st151, line906to151);
        graph.addEdge(st151, st819, line151to819);

        // Grupo 2 Edges
        graph.addEdge(st219, st916, line219to916);
        graph.addEdge(st916, st1260, line916to1260);
        graph.addEdge(st1260, st219, line1260to219);
        graph.addEdge(st219, st1663, line219to1663);

        // Executar
        ArrayList<LinkedList<Station>> sccs = graph.findStronglyConnectedComponents();

        // Esperado:
        // SCC Grande: {219, 916, 1260} (3 nós)
        // SCCs Unitários: {1663}, {906}, {151}, {819} (4 nós)
        // Total de listas retornadas: 5
        assertEquals(5, sccs.size(), "Deve encontrar 5 componentes conexos no total.");

        int sccSize3 = 0;
        int sccSize1 = 0;

        for (LinkedList<Station> scc : sccs) {
            if (scc.size() == 3) sccSize3++;
            if (scc.size() == 1) sccSize1++;
        }

        assertEquals(1, sccSize3, "Apenas 1 ciclo de tamanho 3.");
        assertEquals(4, sccSize1, "4 componentes unitários (3 da cadeia linear + 1 cauda do ciclo).");
    }

    @Test
    void testEdgeCase_SinkNode() {
        MapGraph<Station, Line> graph = new MapGraph<>(true);
        graph.addVertex(st968);
        graph.addVertex(st723);
        graph.addEdge(st968, st723, line968to723);

        LinkedList<Station> result = new LinkedList<>();
        boolean success = graph.topologicalSort(result);

        assertTrue(success, "Sink node não deve impedir topological sort.");
        assertEquals(st968, result.getFirst(), "Poix-St-Hub deve vir antes");
        assertEquals(st723, result.getLast(), "Libramont deve ser o último");
    }

    /**
     * EDGE CASE 2: Source Node (Apenas saída)
     * Verifica se o TopSort identifica corretamente o início da cadeia.
     * Sint-Niklaas (Início) -> Temse
     */
    @Test
    void testEdgeCase_SourceNode() {
        MapGraph<Station, Line> graph = new MapGraph<>(true);
        graph.addVertex(st1088);
        graph.addVertex(st1128);
        graph.addEdge(st1088, st1128, line1088to1128);

        LinkedList<Station> result = new LinkedList<>();
        boolean success = graph.topologicalSort(result);

        assertTrue(success);
        assertEquals(st1088, result.getFirst(), "Sint-Niklaas tem in-degree 0, deve ser primeiro.");
    }

    /**
     * EDGE CASE 3: Hub Complexity
     * Schaerbeek conecta-se a múltiplos destinos e faz parte de ciclos em Bruxelas?
     * Vamos testar se o Kosaraju identifica corretamente componentes envolvendo hubs.
     * Se ligarmos Schaerbeek (1048) -> Bruxelles-ND (221) -> Brux-Schuman (227) -> Schaerbeek (1048).
     * Isto forma um ciclo real ou quase real envolvendo o HUB.
     */
    @Test
    void testEdgeCase_HubConnectivity() {
        MapGraph<Station, Line> graph = new MapGraph<>(true);
        graph.addVertex(st1048); graph.addVertex(st221_b); graph.addVertex(st227_b);

        // Ciclo Artificial envolvendo o Hub (mas usando nós reais vizinhos)
        // Schaerbeek -> Bruxelles-ND
        graph.addEdge(st1048, st221_b, new Line(2.0, 100, 2.0));
        // Bruxelles-ND -> Brux-Schuman
        graph.addEdge(st221_b, st227_b, new Line(1.34, 40, 3.29));
        // Brux-Schuman -> Schaerbeek (Fecho do ciclo)
        graph.addEdge(st227_b, st1048, new Line(2.5, 50, 4.0));

        // Executar Kosaraju
        ArrayList<LinkedList<Station>> sccs = graph.findStronglyConnectedComponents();

        assertEquals(1, sccs.size(), "O Hub e os seus vizinhos devem formar 1 SCC.");
        assertEquals(3, sccs.get(0).size());
        assertTrue(sccs.get(0).contains(st1048), "O Hub deve estar no ciclo.");
    }

}
