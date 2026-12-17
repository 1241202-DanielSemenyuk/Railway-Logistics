package Mapper;

import DTO.StationDTO;
import spatialQuerying.SpatialStation;

import java.util.ArrayList;
import java.util.List;

public class StationMapper {


    public static List<StationDTO> toDTO(List<SpatialStation> stations) {

        List<StationDTO> stationDTOs = new ArrayList<>();
        for (SpatialStation station : stations) {
            stationDTOs.add(new StationDTO(station));
        }

        return stationDTOs;
    }
}
