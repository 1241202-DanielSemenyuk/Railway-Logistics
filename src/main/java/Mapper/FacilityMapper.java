package Mapper;

import model.RailwaySystem.Facility.Facility;
import model.RailwaySystem.Facility.FreightYard;
import model.RailwaySystem.Facility.Station;
import model.RailwaySystem.Facility.Terminal;
import model.RollingStock.Train;

import java.util.*;

public final class FacilityMapper {
    
    
    public static HashMap<Integer,Facility> rowsToFacility(List<Map<String, Object>> rawFacilities) {
        
        HashMap<Integer,Facility> facilities = new HashMap<>();
        
        for(Map<String, Object> row: rawFacilities){


            Integer facilityID = ((Number) row.get("FACILITYID")).intValue();
            String name = (String) row.get("NAME");


            facilities.put(facilityID,new Station(name));


        }
        
        return facilities;
        
    }
}
