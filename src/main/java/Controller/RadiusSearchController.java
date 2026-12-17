package Controller;

import DTO.RadiusSearchResultDTO;
import model.RailwaySystem.RailwayMap;
import spatialQuerying.StationManager;

/**
 * Controller for USEI10 - Radius search and density summary.
 * Delegates KD-tree build and radius search to StationManager.
 */
public class RadiusSearchController {

    private final StationManager stationManager;

    public RadiusSearchController() {
        this.stationManager = RailwayMap.getInstance().getStationManager();
    }

    /**
     * Ensures KD-tree is built (idempotent).
     */
    public void ensureKDTreeBuilt() {
        if (stationManager.getStationByLocation() == null) {
            stationManager.createTreeByLocation();
        }
    }

    /**
     * Performs radius search (USEI10).
     * @param centerLat latitude
     * @param centerLon longitude
     * @param radiusKm radius in km (>0)
     * @return result DTO
     */
    public RadiusSearchResultDTO radiusSearch(double centerLat, double centerLon, double radiusKm) {
        ensureKDTreeBuilt();
        return stationManager.radiusSearch(centerLat, centerLon, radiusKm);
    }

    /**
     * Builds KD-tree and returns a short summary string.
     */
    public String buildKDTreeSummary() {
        ensureKDTreeBuilt();
        int size = stationManager.getStationByLocation().getSize();
        int height = stationManager.getStationByLocation().getHeight();
        var distinctBuckets = stationManager.getStationByLocation().getDistinctBucketSizes();
        return "KD-Tree ready (nodes=" + size + ", height=" + height + ", distinct buckets=" + distinctBuckets + ")";
    }
}
