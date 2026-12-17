package Controller;

import DTO.RadiusSearchResultDTO;
import DTO.StationDTO;
import Mapper.StationMapper;
import model.RailwaySystem.RailwayException;
import model.RailwaySystem.RailwayMap;
import spatialQuerying.StationManager;

import java.util.List;
import java.util.Set;

public class StationManagerController {


    private final StationManager stationManager;

    public StationManagerController(){
        stationManager = RailwayMap.getInstance().getStationManager();
    }

    public List<StationDTO> getStationsByLatitude(double latitude){
        return StationMapper.toDTO(stationManager.getStationsByLatitude(latitude));
    }

    public List<StationDTO> getStationsByLongitude(double longitude) {
        return StationMapper.toDTO(stationManager.getStationsByLongitude(longitude));
    }

    public List<StationDTO> getStationsByTimeZoneGroup(String tzGroup) {
        return StationMapper.toDTO(stationManager.getStationsByTimeZoneGroup(tzGroup));
    }

    public List<StationDTO> getStationsByCountry(String country) {
        return StationMapper.toDTO( stationManager.getStationsByCountry(country));
    }

    public List<StationDTO> getStationsByTimeZoneGroupWindow(List<String> groups) {
        return StationMapper.toDTO(
                stationManager.getStationsByTimeZoneGroupWindow(groups)
        );
    }

    public List<StationDTO> getStationsByTimeZoneGroupAndCountry(String tzGroup, String country) {
        return StationMapper.toDTO(
                stationManager.getStationsByTimeZoneGroupAndCountry(tzGroup, country)
        );
    }

    public RadiusSearchResultDTO radiusSearch(double lat, double lon, double radiusKm){
        if(stationManager.getStationByLocation() == null){
            throw new RailwayException("KD-Tree not built. Please build it first (Option 7).");
        }
        return stationManager.radiusSearch(lat, lon, radiusKm);
    }

    public String buildLocationTree() {

        if(stationManager.getStationByLocation() == null){
            stationManager.createTreeByLocation();
        }


        int size = stationManager.getStationByLocation().getSize();
        int height = stationManager.getStationByLocation().getHeight();
        Set<Integer> distinctBuckets = stationManager.getStationByLocation().getDistinctBucketSizes();

        return "##############################\nKD-Tree created successfully!\nTotal Nodes: " + size + "\nHeight:"+ height +"\nDistinct buckets: " + distinctBuckets + "\n##############################\n";

    }


}
