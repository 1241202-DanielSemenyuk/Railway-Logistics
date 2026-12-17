package model;

import DTO.FreightDTO;
import graph.Line;
import graph.RailNetwork;
import graph.Station;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RoutePlannerTest {

    private RailNetwork network;

    @BeforeEach
    void setUp() {
        // No setup needed for RailNetwork anymore
    }

    @Test
    void testPlanRouteShortestPath() {
        // Setup RoutePlanner in test mode
        RoutePlanner planner = new RoutePlanner(true);

        // Setup Graph
        // A(1) --10--> B(2) --10--> C(3)
        // A(1) --50--> C(3)
        Station s1 = new Station(1, "A", 0, 0, 0, 0);
        Station s2 = new Station(2, "B", 0, 0, 0, 0);
        Station s3 = new Station(3, "C", 0, 0, 0, 0);

        planner.addTestStation(s1);
        planner.addTestStation(s2);
        planner.addTestStation(s3);

        // Add edges
        planner.addTestLine(s1, s2, new Line(10, 0, 0));
        planner.addTestLine(s2, s3, new Line(10, 0, 0));
        planner.addTestLine(s1, s3, new Line(50, 0, 0)); // Direct but longer

        // Freight from A to C
        FreightDTO freight = new FreightDTO(1, 1, 3, new Date(), 1);

        planner.planRoute(freight, null, null);

        LinkedList<Station> path = planner.getPath();

        assertNotNull(path);
        assertEquals(3, path.size());
        assertEquals(s1, path.get(0));
        assertEquals(s2, path.get(1));
        assertEquals(s3, path.get(2));

        // Test no path
        Station s4 = new Station(4, "D", 0, 0, 0, 0);
        planner.addTestStation(s4);
        FreightDTO freight2 = new FreightDTO(2, 1, 4, new Date(), 1);

        planner.planRoute(freight2, null, null);
        assertNull(planner.getPath());
    }
}
