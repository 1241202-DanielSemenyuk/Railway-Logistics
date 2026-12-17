package DTO;

import Utilities.DistanceNameKey;
import spatialQuerying.trees.AVL;

import java.util.Map;

public class RadiusSearchResultDTO {
    private final AVL<DistanceNameKey> sorted;
    private final Map<String, Integer> byCountry;
    private final Map<Boolean, Integer> byIsCity;
    private final String complexity;

    public RadiusSearchResultDTO(AVL<DistanceNameKey> sorted,
                                 Map<String,Integer> byCountry,
                                 Map<Boolean, Integer> byIsCity,
                                 String complexity) {
        this.sorted = sorted;
        this.byCountry = byCountry;
        this.byIsCity = byIsCity;
        this.complexity = complexity;

    }

    public AVL<DistanceNameKey> getSorted() { return sorted; }
    public Map<String, Integer> getByCountry() { return byCountry; }
    public Map<Boolean, Integer> getByIsCity() { return byIsCity; }
    public String getComplexity() { return complexity; }

}
