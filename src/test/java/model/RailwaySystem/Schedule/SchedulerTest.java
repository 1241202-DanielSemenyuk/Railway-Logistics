package model.RailwaySystem.Schedule;

import model.RailwaySystem.Segment;
import model.RollingStock.Train;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class SchedulerTest {

    private TrackRegistry registry;

    @BeforeEach
    void setUp() {
        TrackRegistry.reset();
        registry = TrackRegistry.getInstance();
    }

    @Test
    void testSegmentConflictWithSameId() {
        // Two different objects, same ID
        Segment s1 = new Segment(100, 1000, 1, 1000, true);
        Segment s2 = new Segment(100, 1000, 1, 1000, true);

        assertEquals(s1, s2, "Segments with same ID should be equal");

        LocalDateTime start = LocalDateTime.now();
        LocalDateTime end = start.plusMinutes(10);
        Train t1 = new Train(1, new ArrayList<>(), new ArrayList<>(), 100.0);

        registry.bookSegment(s1, start, end, t1);

        assertNotNull(registry.getSegmentConflict(s2, start, end),
                "Conflict should be detected using s2 referencing s1's booking");
    }
}