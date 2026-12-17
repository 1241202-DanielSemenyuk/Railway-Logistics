package Controller;

import DTO.FreightDTO;
import DTO.LocomotiveDTO;
import DTO.LocomotivesDTO;
import DTO.WagonDTO;
import RoutePlanner.DBRailNetwork;
import databaseMngt.QueryExecutor;
import graph.Station;
import repository.FreightDBRepository;
import repository.RouteRepository;
import repository.StationDBRepository;

import java.util.Date;
import java.util.List;

public class AssembleAssignTrainController {

    private final FreightDBRepository freightRepository;
    private final StationDBRepository stationRepository;
    private final RouteRepository routeRepository;
    private final QueryExecutor queryExecutor;
    private final DBRailNetwork dbRailNetwork;

    public AssembleAssignTrainController() {
        this.routeRepository = RouteRepository.getInstance();
        this.queryExecutor = QueryExecutor.getInstance();
        this.freightRepository = new FreightDBRepository();
        this.stationRepository = new StationDBRepository();
        this.dbRailNetwork = DBRailNetwork.getInstance();
    }

    public List<FreightDTO> getAvailableFreights() {
        return freightRepository.getPendingFreights();
    }

    public String getStationName(int id) {
        Station station = stationRepository.getStationById(id);
        return station != null ? station.getName() : "Unknown Station";
    }

    public double getFreightTotalWeight(int freightId) {

        RouteRepository repo = RouteRepository.getInstance();
        RouteRepository.RoutePlan routePlan = repo.getRoutePlan(freightId);

        return routePlan.getTotalCargoWeight();
    }


    public int getGoodType(FreightDTO selectedFreight) {
        RouteRepository.RoutePlan routePlan = routeRepository.getRoutePlan(selectedFreight.getFreightID());

        if (routePlan == null) {
            return -1;
        }

        return routePlan.getCargoType();
    }

    public List<WagonDTO> getAvailableWagons(int goodType) {
        return queryExecutor.getAvailableWagonsByGoodType(goodType);
    }

    public double getDistanceFromOrigin(int originId, int destinationId) {

        Station origin = dbRailNetwork.getStationById(originId);
        Station dest   = dbRailNetwork.getStationById(destinationId);

        if (origin == null || dest == null) {
            return Double.POSITIVE_INFINITY;
        }

        return dbRailNetwork.shortestDistanceDijkstra(origin, dest);
    }

    public List<LocomotivesDTO> getAvailableLocomotives() {
        return queryExecutor.getAllAvailableLocomotives();
    }

    public double getTotalWagonsWeight(List<WagonDTO> selectedWagons) {
        return selectedWagons.stream()
                .mapToDouble(WagonDTO::getWagonWeight)
                .sum();
    }

    public double calculateMinimumForceRequired(double totalCompositionWeight) {
        double g = 9.81; // m/s²
        double rollingResistance = 0.003; // coeficient
        double forceN = totalCompositionWeight * g * rollingResistance; // force in N

        return forceN / 1000.0; // convert kN
    }

    public void assignTrainToFreight(FreightDTO selectedFreight, List<WagonDTO> selectedWagons, List<LocomotivesDTO> selectedLocomotives,int trainID) {

        for (LocomotivesDTO loco : selectedLocomotives) {
            queryExecutor.assignLocomotiveToTrain(loco.getPlateNumber(), trainID);
        }

        for (WagonDTO wagon : selectedWagons) {
            queryExecutor.assignWagonToFreight(wagon.getPlateNumber(), selectedFreight.getFreightID());
        }

        queryExecutor.assignTrainToFreight(selectedFreight.getFreightID(), trainID);

    }

    public double getMaxTrainLength(List<LocomotivesDTO> selectedLocomotives, List<WagonDTO> selectedWagons) {

        double totalLength = 0.0;

        for (LocomotivesDTO loco : selectedLocomotives) {
            totalLength += loco.getLength();
        }

        for (WagonDTO wagon : selectedWagons) {
            totalLength += wagon.getLength();
        }

        return totalLength;

    }

    public void registerTrain(int trainID, Date date, double maxLength,String operatorID) {
        queryExecutor.registerTrain(trainID, date, maxLength, operatorID);
    }
}
