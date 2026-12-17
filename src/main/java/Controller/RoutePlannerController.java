package Controller;

import DTO.FreightDTO;
import databaseMngt.QueryExecutor;
import graph.Station;
import model.GoodType;
import model.RoutePlanner;
import repository.FreightDBRepository;
import repository.StationDBRepository;
import repository.RouteRepository;
import RoutePlanner.DBRailNetwork;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

public class RoutePlannerController {

    private final FreightDBRepository freightRepository;
    private final StationDBRepository stationRepository;
    private final RouteRepository routeRepository;
    private final RoutePlanner routePlanner;
    private final DBRailNetwork railNetwork;
    private final QueryExecutor queryExecutor;

    public RoutePlannerController() {
        this.freightRepository = new FreightDBRepository();
        this.stationRepository = new StationDBRepository();
        this.routeRepository = RouteRepository.getInstance();
        this.routePlanner = new RoutePlanner();
        this.railNetwork = DBRailNetwork.getInstance();
        this.queryExecutor = QueryExecutor.getInstance();
    }

    public List<FreightDTO> getPendingFreights() {
        return freightRepository.getPendingFreights();
    }

    public int createFreight(int freightID, int originId, int destinationId, int freightType, Date creationDate) {
        return freightRepository.createFreight(freightID, originId, destinationId, freightType,creationDate);
    }

    public void planRoute(FreightDTO freight, Map<GoodType, Integer> load, Map<GoodType, Integer> unload) {
        routePlanner.planRoute(freight, load, unload);
    }

    public LinkedList<Station> getPlannedPath() {
        return routePlanner.getPath();
    }

    public boolean saveCurrentPlan() {
        FreightDTO f = routePlanner.getFreight();
        LinkedList<Station> path = routePlanner.getPath();
        Map<GoodType, Integer> load = routePlanner.getLoadedCargo();
        Map<GoodType, Integer> unload = routePlanner.getUnloadedCargo();
        if (f == null || path == null || path.isEmpty()) return false;
        routeRepository.saveRoutePlan(f, path, load, unload);
        return true;
    }


    public String formatFreightLine(FreightDTO f) {
        // 1. Obter nomes das estações
        Station origin = stationRepository.getStationById(f.getOriginId());
        Station destination = stationRepository.getStationById(f.getDestinationId());

        // Tratamento de nulos para evitar crash se a estação não existir
        String originName = (origin != null) ? origin.getName() : "ID:" + f.getOriginId();
        String destName = (destination != null) ? destination.getName() : "ID:" + f.getDestinationId();

        // 2. Formatar a data (Ex: 03/01/2026 14:30)
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        String formattedDate = (f.getCreationDate() != null)
                ? sdf.format(f.getCreationDate())
                : "N/A";

        // 3. Formatar como colunas usando String.format
        // %-4d  : Inteiro alinhado à esquerda, ocupa 4 espaços
        // %-20s : String alinhada à esquerda, ocupa 20 espaços (corta se for maior)
        // %s    : String normal

        // Layout:  | ID | Origem -> Destino | Data | Tipo |
        return String.format("| %-4d | %-15s -> %-15s | %-16s | Tipo: %d |",
                f.getFreightID(),
                truncate(originName, 15), // Função auxiliar opcional para não quebrar a tabela
                truncate(destName, 15),
                formattedDate,
                f.getFreightType());
    }

    // Pequeno auxiliar para cortar nomes muito longos e manter a tabela alinhada
    private String truncate(String str, int width) {
        if (str.length() > width) {
            return str.substring(0, width - 3) + "...";
        }
        return str;
    }

    public String getOriginAndDestination (FreightDTO f){
        Station origin = stationRepository.getStationById(f.getOriginId());
        Station destination = stationRepository.getStationById(f.getDestinationId());
        String originName = origin != null ? origin.getName() : String.valueOf(f.getOriginId());
        String destName = destination != null ? destination.getName() : String.valueOf(f.getDestinationId());

        return "Route: " + originName + " -> " + destName;
    }

    public Map<String,Integer> getAllowedCargo(int freightTypeID) {
        return queryExecutor.getAllowedCargoes(freightTypeID);
    }

    public Map<String,Integer> getCargo() {
        return queryExecutor.getCargoes();
    }

    public Map<String,Integer> getFreightTypes() {
        return queryExecutor.getFreightTypes();
    }
}
