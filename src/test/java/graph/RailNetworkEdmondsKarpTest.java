package graph;

import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

public class RailNetworkEdmondsKarpTest {

    private RailNetwork rn;
    private MapGraph<Station, Line> graph;
    private HashMap<Integer, Station> stationMap;

    @Before
    public void setUp() throws Exception {
        rn = RailNetwork.getInstance();
        graph = new MapGraph<>(true);
        stationMap = new HashMap<>();

        //create graph
        Field directedGraphField = RailNetwork.class.getDeclaredField("directedGraph");
        directedGraphField.setAccessible(true);
        directedGraphField.set(rn, graph);

        //create sationByID map
        Field stationByIdField = RailNetwork.class.getDeclaredField("stationById");
        stationByIdField.setAccessible(true);
        stationByIdField.set(rn, stationMap);
    }

    @Test
    public void testEdmondsKarpSimpleNetwork() {

        Station s = new Station(0, "S", 0, 0, 0, 0);
        Station a = new Station(1, "A", 0, 0, 0, 0);
        Station b = new Station(2, "B", 0, 0, 0, 0);
        Station t = new Station(3, "T", 0, 0, 0, 0);

        graph.addVertex(s);
        graph.addVertex(a);
        graph.addVertex(b);
        graph.addVertex(t);

        stationMap.put(0, s);
        stationMap.put(1, a);
        stationMap.put(2, b);
        stationMap.put(3, t);

        graph.addEdge(s, a, new Line(0, 10, 0));
        graph.addEdge(s, b, new Line(0, 5, 0));
        graph.addEdge(a, b, new Line(0, 15, 0));
        graph.addEdge(a, t, new Line(0, 10, 0));
        graph.addEdge(b, t, new Line(0, 10, 0));

        assertEquals(15.0, rn.getFlowBetweenHubs(0, 3), 0.0001);
    }

    @Test
    public void testOriginDoesNotExist() {
        assertEquals(0.0, rn.getFlowBetweenHubs(99, 1), 0.0001);
    }

    @Test
    public void testDestinationDoesNotExist() {

        Station s = new Station(0, "S", 0, 0, 0, 0);

        graph.addVertex(s);
        stationMap.put(0, s);

        assertEquals(0.0, rn.getFlowBetweenHubs(0, 99), 0.0001);
    }

    @Test
    public void testSameOriginAndDestination() {

        Station s = new Station(0, "S", 0, 0, 0, 0);

        graph.addVertex(s);
        stationMap.put(0, s);

        assertEquals(0.0, rn.getFlowBetweenHubs(0, 0), 0.0001);
    }

    @Test
    public void testNoPathBetweenNodes() {

        Station s = new Station(0, "S", 0, 0, 0, 0);
        Station t = new Station(1, "T", 0, 0, 0, 0);

        graph.addVertex(s);
        graph.addVertex(t);

        stationMap.put(0, s);
        stationMap.put(1, t);

        assertEquals(0.0, rn.getFlowBetweenHubs(0, 1), 0.0001);
    }

    @Test
    public void testMultiplePaths() {

        Station s = new Station(0, "S", 0, 0, 0, 0);
        Station a = new Station(1, "A", 0, 0, 0, 0);
        Station t = new Station(2, "T", 0, 0, 0, 0);

        graph.addVertex(s);
        graph.addVertex(a);
        graph.addVertex(t);

        stationMap.put(0, s);
        stationMap.put(1, a);
        stationMap.put(2, t);

        graph.addEdge(s, a, new Line(0, 5, 0));
        graph.addEdge(a, t, new Line(0, 5, 0));
        graph.addEdge(s, t, new Line(0, 3, 0));

        assertEquals(8.0, rn.getFlowBetweenHubs(0, 2), 0.0001);
    }

    /*@Test
    public void testParallelEdges() {

        Station s = new Station(0, "S", 0, 0, 0, 0);
        Station t = new Station(1, "T", 0, 0, 0, 0);

        graph.addVertex(s);
        graph.addVertex(t);

        stationMap.put(0, s);
        stationMap.put(1, t);

        graph.addEdge(s, t, new Line(0, 4, 0));
        graph.addEdge(s, t, new Line(0, 6, 0));

        assertEquals(10.0, rn.getFlowBetweenHubs(0, 1), 0.0001);
    }
     */

    @Test
    public void testZeroCapacityEdges() {

        Station s = new Station(0, "S", 0, 0, 0, 0);
        Station t = new Station(1, "T", 0, 0, 0, 0);

        graph.addVertex(s);
        graph.addVertex(t);

        stationMap.put(0, s);
        stationMap.put(1, t);

        graph.addEdge(s, t, new Line(0, 0, 0));

        assertEquals(0.0, rn.getFlowBetweenHubs(0, 1), 0.0001);
    }
}
