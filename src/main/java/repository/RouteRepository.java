package repository;

import DTO.FreightDTO;
import graph.Station;
import model.GoodType;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory repository for storing planned routes and cargo operations
 * produced by the Route Planner functionality. No DDL changes required.
 */
public class RouteRepository {

    public static final class RoutePlan {
        private final FreightDTO freight;
        private final List<Station> path; // ordered list of stations
        private final Map<GoodType, Integer> loadedCargo;   // cargo to load at origin
        private final Map<GoodType, Integer> unloadedCargo; // cargo to unload at destination
        private final Date savedAt;

        public RoutePlan(FreightDTO freight,
                         List<Station> path,
                         Map<GoodType, Integer> loadedCargo,
                         Map<GoodType, Integer> unloadedCargo) {
            this.freight = freight;
            this.path = path == null ? Collections.emptyList() : new ArrayList<>(path);
            this.loadedCargo = loadedCargo == null ? Collections.emptyMap() : new LinkedHashMap<>(loadedCargo);
            this.unloadedCargo = unloadedCargo == null ? Collections.emptyMap() : new LinkedHashMap<>(unloadedCargo);
            this.savedAt = new Date();
        }

        public FreightDTO getFreight() { return freight; }
        public List<Station> getPath() { return new ArrayList<>(path); }
        public Map<GoodType, Integer> getLoadedCargo() { return new LinkedHashMap<>(loadedCargo); }
        public Map<GoodType, Integer> getUnloadedCargo() { return new LinkedHashMap<>(unloadedCargo); }
        public Date getSavedAt() { return (Date) savedAt.clone(); }
        public int getCargoType() {
            if (loadedCargo.isEmpty()) return -1; // ou lança exceção
            return loadedCargo.entrySet().iterator().next().getKey().getId();
        }
        public int getCargoQuantity() {
            return loadedCargo.isEmpty() ? 0 : loadedCargo.values().iterator().next();
        }
        // Assuming each unit of cargo weighs 5 KGs since no weight info has been provided
        public double getTotalCargoWeight() {
            return loadedCargo.values().stream()
                    .mapToDouble(integer -> 5 * integer)
                    .sum();
        }
    }

    private static RouteRepository instance;
    private final Map<Integer, RoutePlan> plansByFreightId;

    private RouteRepository() {
        this.plansByFreightId = new ConcurrentHashMap<>();
    }

    public static synchronized RouteRepository getInstance() {
        if (instance == null) instance = new RouteRepository();
        return instance;
    }

    public void saveRoutePlan(FreightDTO freight,
                              List<Station> path,
                              Map<GoodType, Integer> load,
                              Map<GoodType, Integer> unload) {
        if (freight == null) throw new IllegalArgumentException("Freight cannot be null");
        RoutePlan plan = new RoutePlan(freight, path, load, unload);
        plansByFreightId.put(freight.getFreightID(), plan);
    }

    public RoutePlan getRoutePlan(int freightId) {
        return plansByFreightId.get(freightId);
    }

    public List<RoutePlan> listAllPlans() {
        return new ArrayList<>(plansByFreightId.values());
    }

    public boolean hasPlan(int freightId) { return plansByFreightId.containsKey(freightId); }
}
