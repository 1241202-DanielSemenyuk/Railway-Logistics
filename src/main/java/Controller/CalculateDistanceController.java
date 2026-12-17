package Controller;

import DTO.LocomotiveDTO;
import Mapper.LocomotiveModelMapper;
import databaseMngt.QueryExecutor;
import model.RailwaySystem.Facility.Facility;
import model.RailwaySystem.RailwayMap;
import model.RailwaySystem.Travel;
import model.RollingStock.Locomotive;
import model.RollingStock.RollingStockModel.LocomotiveModel.LocomotiveModel;
import repository.FacilityRepository;
import repository.LocomotiveModelRepository;

import java.io.IOException;
import java.sql.SQLException;
import java.util.*;

public class CalculateDistanceController {

    private HashMap<Integer, Facility> facilitiesDTO;

    public CalculateDistanceController() {
        this.facilitiesDTO = new HashMap<>(QueryExecutor.getInstance().queryGetFacilities());
    }

    public List<LocomotiveDTO> getLocomotivesDTO() {
        List<LocomotiveModel> locomotives = QueryExecutor.getInstance().getLocomotiveModels();
        return new ArrayList<>(LocomotiveModelMapper.toDTO(locomotives));
    }

    public HashMap<Integer, Facility> getFacilitiesDTO() {
        return new HashMap<>(facilitiesDTO);
    }

    public List<String> getConnectingFacilities(String facilityName) {

        int facilityId = facilitiesDTO.entrySet()
                .stream()
                .filter(e -> e.getValue().getName().equals(facilityName))
                .map(Map.Entry::getKey)
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Facility not found: " + facilityName));

        HashMap<Integer, Facility> connected = QueryExecutor.getInstance().getConnectedFacilities(facilityId);

        return connected.values()
                .stream()
                .map(Facility::getName)
                .toList();
    }

    public double calculateTime(String start, String end, LocomotiveDTO locomotiveDTO) throws SQLException, IOException {



        return Travel.calculateTimeTravel(
                new Locomotive("null", LocomotiveModelMapper.fromDTO(locomotiveDTO), 1, "null"),
                QueryExecutor.getInstance().getLineBetween(start,end)
        );
    }
}
