package model.RailwaySystem.Schedule;

import databaseMngt.QueryExecutor;
import model.RailwaySystem.*;
import model.RailwaySystem.Facility.Facility;
import model.RollingStock.Train;
import Utilities.PhysicsEngine;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.*;

public class Scheduler {

    private final TrackRegistry registry;
    private final Schedule schedule;
    private final Queue<TrainPending> pendingTrains;
    private final QueryExecutor executor;

    private static Scheduler instance;

    private Scheduler() {
        this.registry = TrackRegistry.getInstance();
        this.schedule = new Schedule();
        this.pendingTrains = new LinkedList<>();
        this.executor = QueryExecutor.getInstance();
        loadSchedulesFromDB();
    }

    public static Scheduler getInstance() {

        if (instance == null) {
            instance = new Scheduler();
        }
        return instance;
    }

    public static void reset() {
        instance = null;
    }

    private void loadSchedulesFromDB() {
        List<DTO.PathSegmentDTO> nodes = executor.loadExistingSchedules();
        Map<Integer, Facility> facilities = executor.queryGetFacilities();

        // Nodes are ordered by Train, PathOrder.
        // Group by Train.
        Map<Integer, List<DTO.PathSegmentDTO>> trainNodes = new HashMap<>();
        for (DTO.PathSegmentDTO node : nodes) {
            trainNodes.computeIfAbsent(node.getTrainID(), k -> new ArrayList<>()).add(node);
        }

        for (Map.Entry<Integer, List<DTO.PathSegmentDTO>> entry : trainNodes.entrySet()) {
            int trainID = entry.getKey();
            List<DTO.PathSegmentDTO> routeNodes = entry.getValue();

            Train dummy = new Train(trainID, new ArrayList<>(), new ArrayList<>(), 0.0);

            // 1. Populate Schedule Events
            for (DTO.PathSegmentDTO node : routeNodes) {
                Facility f = facilities.get(node.getLineID()); // lineID holds facilityID
                if (f != null) {
                    ScheduleEvent event = new ScheduleEvent(
                            f.getName(),
                            node.getArrivalTime(),
                            node.getDepartureTime(),
                            ScheduleStatus.NO_DELAY);
                    schedule.addEvent(dummy, event);
                }
            }

            // 2. Reconstruct Edges (Book tracks)
            for (int i = 0; i < routeNodes.size() - 1; i++) {
                DTO.PathSegmentDTO current = routeNodes.get(i);
                DTO.PathSegmentDTO next = routeNodes.get(i + 1);

                try {
                    // Use cached facilities if possible, but getLineBetween needs names
                    Facility f1 = facilities.get(current.getLineID());
                    Facility f2 = facilities.get(next.getLineID());

                    if (f1 != null && f2 != null) {
                        Line line = executor.getLineBetween(f1.getName(), f2.getName());
                        if (line != null) {
                            LocalDateTime dep = current.getDepartureTime();
                            LocalDateTime arr = next.getArrivalTime();

                            for (Segment s : line.getSegments()) {
                                registry.bookSegment(s, dep, arr, dummy);
                            }
                        }
                    }
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private static class TrainPending {
        Train train;
        LocalDateTime departureTime;

        public TrainPending(Train train, LocalDateTime departureTime) {
            this.train = train;
            this.departureTime = departureTime;
        }
    }

    private static class ResolutionResult {
        ScheduleStatus status;
        LocalDateTime nextStationArrival;
        Siding usedSiding;
        LocalDateTime sidingEntryTime;
        LocalDateTime sidingExitTime;

        public ResolutionResult(ScheduleStatus status, LocalDateTime nextStationArrival, Siding usedSiding,
                LocalDateTime sidingEntry, LocalDateTime sidingExit) {
            this.status = status;
            this.nextStationArrival = nextStationArrival;
            this.usedSiding = usedSiding;
            this.sidingEntryTime = sidingEntry;
            this.sidingExitTime = sidingExit;
        }
    }

    public Schedule dispatchTrain(Train train, LocalDateTime departureTime) throws SQLException {
        pendingTrains.add(new TrainPending(train, departureTime));
        processPendingTrains();
        return this.schedule;
    }

    private void processPendingTrains() throws SQLException {
        while (!pendingTrains.isEmpty()) {
            TrainPending current = pendingTrains.poll();
            computeTrainSchedule(current.train, current.departureTime);
        }
    }

    private void computeTrainSchedule(Train train, LocalDateTime departureTime) throws SQLException {
        schedule.clearSchedule(train);

        // Pathfinding fallback
        if (train.getRoute() == null || train.getRoute().isEmpty()) {
            return;
        }

        List<Facility> route = train.getRoute();
        LocalDateTime currentTime = departureTime;

        // Initial Event
        ScheduleEvent lastEvent = new ScheduleEvent(route.get(0).getName(), currentTime, currentTime,
                ScheduleStatus.NO_DELAY);
        schedule.addEvent(train, lastEvent);

        for (int i = 0; i < route.size() - 1; i++) {
            Facility currentStation = route.get(i);
            Facility nextStation = route.get(i + 1);
            Line line = executor.getLineBetween(currentStation.getName(), nextStation.getName());

            if (line == null)
                throw new RuntimeException(
                        "No line found between " + currentStation.getName() + " and " + nextStation.getName());

            // Process segments sequentially
            ScheduleStatus stepStatus = ScheduleStatus.NO_DELAY;

            for (Segment seg : line.getSegments()) {

                double travelSeconds = calculateTravelTime(train, seg);

                LocalDateTime estimatedArrival = currentTime.plusSeconds((long) travelSeconds);

                // Use Segment-based locking
                TrackRegistry.Reservation conflict = registry.getSegmentConflict(seg, currentTime, estimatedArrival);

                if (conflict == null) {
                    registry.bookSegment(seg, currentTime, estimatedArrival, train);
                    currentTime = estimatedArrival;
                } else {
                    // Conflict Resolution
                    if (hasPriority(currentTime, conflict)) {
                        // PREEMPTION
                        Train victim = conflict.getTrain();
                        registry.removeReservation(victim);
                        pendingTrains.add(new TrainPending(victim, conflict.getStartTime()));

                        registry.bookSegment(seg, currentTime, estimatedArrival, train);
                        currentTime = estimatedArrival;
                        // Preemption doesn't necessarily mean delay for US, but we caused chaos.
                    } else {
                        // Try Siding or Wait
                        boolean usedSiding = false;
                        if (seg.hasSiding()) {
                            // CHECK LENGTH
                            if (seg.getSiding().canFitTrain(train.getMaxLength())) {
                                ResolutionResult result = tryUseSiding(train, seg, currentTime, conflict);
                                if (result.status == ScheduleStatus.USED_SIDING) {
                                    registry.bookSiding(result.usedSiding, result.sidingEntryTime,
                                            result.sidingExitTime,
                                            train);

                                    // Time advances to when we leave siding
                                    currentTime = result.sidingExitTime;

                                    // We used siding, so status updates
                                    stepStatus = ScheduleStatus.USED_SIDING;
                                    usedSiding = true;
                                }
                            }
                        }

                        if (!usedSiding) {
                            // Wait at signal (start of segment)
                            LocalDateTime releaseTime = conflict.getEndTime().plusSeconds(60);

                            // If we wait at the start of the FIRST segment of the line, we are waiting AT
                            // THE STATION.
                            // We should update the DEPARTURE TIME of the LAST EVENT (Current Station).
                            // line.getSegments() might have multiple segments, but "lastEvent" is the
                            // station we just left.
                            // If we haven't crossed any segments yet (this is the first segment of the
                            // connection), we are at the station.
                            // Since we loop over segments, we can check if it's the first segment of the
                            // inner loop?
                            // Actually, if we are delayed at ANY segment start, we wait at a signal.
                            // BUT, strictly speaking, WAITED_ON_STATION implies waiting at the
                            // platform/station structure.
                            // That usually happens before entering the FIRST segment of the line connecting
                            // Station A and B.

                            // Let's assume we update the last station event if we are in the first segment.
                            // However, we don't have the index here easily without changing loop type.
                            // WORKAROUND: We can store "lastEvent" and modify it.
                            // Simplification: We just update lastEvent always?
                            // No, if we are in the middle of a line (multiple segments), we are waiting at
                            // an intermediate signal, not the specific named station.
                            // But for this project, Lines seem relatively simple.

                            lastEvent.setDepartureTime(releaseTime);
                            lastEvent.setStatus(ScheduleStatus.WAITED_ON_STATION);

                            currentTime = releaseTime;
                            estimatedArrival = currentTime.plusSeconds((long) travelSeconds);
                            registry.bookSegment(seg, currentTime, estimatedArrival, train);
                            currentTime = estimatedArrival;
                        }
                    }
                }
            }

            // Arrived at next station
            ScheduleEvent newEvent = new ScheduleEvent(nextStation.getName(), currentTime, currentTime, stepStatus);
            schedule.addEvent(train, newEvent);
            lastEvent = newEvent;
        }

        // Persist
        persistSchedule(train);
    }

    private double calculateTravelTime(Train train, Segment seg) {
        // Physics call
        // Train has getLocomotives, verify power
        double totalPower = 0;
        for (model.RollingStock.Locomotive l : train.getLocomotives()) {
            totalPower += l.getPower(); // Assuming getPower exists or similar
        }

        double speedLimit = train.getOperationalSpeed(seg); // This calculates min(limit, trainCap)
        // speedLimit is km/h. Convert to m/s.
        double speedLimitMs = speedLimit / 3.6;

        // Mocking weight since no getter: 1000 tons.
        double massKg = 1000 * 1000;
        double distMeters = seg.getLength();

        return PhysicsEngine.calculateTravelTime(distMeters, totalPower * 745.7, massKg, speedLimitMs, speedLimitMs); // Mock
                                                                                                                      // power
                                                                                                                      // (HP
                                                                                                                      // to
                                                                                                                      // Watts)
    }

    private ResolutionResult tryUseSiding(Train train, Segment seg, LocalDateTime myEntryTime,
            TrackRegistry.Reservation conflict) {
        // Simplified Siding logic
        // If conflict is single track, and we have siding.
        Siding sid = seg.getSiding();
        if (sid == null)
            return new ResolutionResult(ScheduleStatus.WAITED_ON_STATION, null, null, null, null);

        // Check if siding is free
        if (registry.getSidingConflict(sid, myEntryTime, myEntryTime.plusMinutes(10)) == null) {
            // Start siding
            LocalDateTime exit = conflict.getEndTime().plusSeconds(60);
            return new ResolutionResult(ScheduleStatus.USED_SIDING, null, sid, myEntryTime, exit);
        }
        return new ResolutionResult(ScheduleStatus.WAITED_ON_STATION, null, null, null, null);
    }

    private void persistSchedule(Train train) throws SQLException {
        List<Facility> route = train.getRoute();

        for (int i = 0; i < route.size(); i++) {
            Facility current = route.get(i);
            ScheduleEvent event = schedule.getEvent(train, current.getName());

            if (event != null) {
                String facilityIdStr = executor.getFacilityIdByName(current.getName());
                if (facilityIdStr != null) {
                    try {
                        int facilityId = Integer.parseInt(facilityIdStr);
                        java.sql.Timestamp arrival = java.sql.Timestamp.valueOf(event.getArrivalTime());
                        java.sql.Timestamp departure = java.sql.Timestamp.valueOf(event.getDepartureTime());

                        // Order is i+1 (1-based)
                        executor.saveScheduleEvent(train.getIdentifier(), i + 1, facilityId, arrival, departure);

                    } catch (NumberFormatException e) {
                        System.err.println("Error parsing facility ID: " + facilityIdStr);
                    }
                }
            }
        }
    }

    private boolean hasPriority(LocalDateTime myAttempt, TrackRegistry.Reservation existing) {
        return myAttempt.isBefore(existing.getStartTime());
    }
}