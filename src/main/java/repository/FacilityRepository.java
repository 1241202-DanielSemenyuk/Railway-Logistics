package repository;

import java.util.HashSet;

public final class FacilityRepository {

    private static FacilityRepository instance;
    private HashSet<String> facilities;

    private FacilityRepository() {
        this.facilities = new HashSet<>();
    }

    public static FacilityRepository getInstance() {
        if (instance == null) {
            instance = new FacilityRepository();
        }
        return instance;
    }

    public HashSet<String> getFacilities() {
        return facilities;
    }

    public void addFacility(String facility){
        facilities.add(facility);
    }
}
