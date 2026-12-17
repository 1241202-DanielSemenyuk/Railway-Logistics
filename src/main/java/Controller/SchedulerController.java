package Controller;

import databaseMngt.QueryExecutor;
import graph.Station;
import model.RailwaySystem.Facility.Facility;
import model.RollingStock.*;
import repository.RouteRepository;

import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;

public class SchedulerController {

    private QueryExecutor executor;

    public SchedulerController() {
        executor = QueryExecutor.getInstance();
    }

    public List<Train> loadTrains() {
        return new ArrayList<>(executor.queryGetTrains());
    }

    public List<Train> getUnscheduledTrains() {
        List<Train> all = loadTrains();
        return all.stream()
                .filter(t -> !executor.isTrainScheduled(t.getIdentifier()))
                .collect(Collectors.toList());
    }

    public List<Facility> calculateAutoRoute(Train train) throws SQLException {

        // Check for locomotives (N check)
        if (train.getLocomotives() == null || train.getLocomotives().isEmpty()) {
            return null;
        }

        // Check for freights (N check)
        List<Freight> freights = train.getFreights();
        if (freights == null || freights.isEmpty()) {
            return null;
        }

        // Search for a valid plan among all freights
        // We will try to find *one* plan from any of the freights and assume it applies
        // to the train.

        List<Station> missionStations = null;

        model.RoutePlanner planner = new model.RoutePlanner();

        for (Freight f : freights) {
            // Check if plan exists in repo first? User wants dynamic calculation.
            // But we need params for RoutePlanner.
            // Assumption: Freight has getters for origin/dest/type/date
            DTO.FreightDTO freightDTO = new DTO.FreightDTO(
                    f.getFreightID(),
                    f.getOriginId(),
                    f.getDestinationId(),
                    f.getCreationDate(),
                    f.getFreightType());

            planner.planRoute(freightDTO, null, null);
            LinkedList<Station> path = planner.getPath();

            if (path != null && !path.isEmpty()) {
                missionStations = path;
                break; // Found a valid path for one freight, assuming shared route for the train
            }
        }

        if (missionStations == null || missionStations.isEmpty()) {
            return null;
        }

        List<Facility> route = new LinkedList<>();
        // Cache facilities to avoid repeated queries in loop if possible,
        // or just query efficiently. using queryGetFacilities() once is better.
        HashMap<Integer, Facility> facilities = executor.queryGetFacilities();

        for (Station s : missionStations) {
            Facility f = facilities.get(s.getId());
            if (f != null)
                route.add(f);
        }
        return route;
    }
}