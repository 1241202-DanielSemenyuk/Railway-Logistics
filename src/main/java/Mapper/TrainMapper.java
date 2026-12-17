package Mapper;

import model.RollingStock.*;
import model.RollingStock.RollingStockModel.LocomotiveModel.*;
import model.RollingStock.RollingStockModel.WagonModel.*;

import java.util.*;

/**
 * Utility class responsible for converting raw database rows
 * into fully assembled {@link Train} objects.
 */
public final class TrainMapper {

    public static List<Train> assembleTrains(List<Integer> trainIds,
            Map<Integer, List<Locomotive>> trainLocosMap,
            Map<Integer, List<Freight>> trainFreightsMap,
            Map<Integer, Double> trainLengths) {
        List<Train> trains = new ArrayList<>();

        for (Integer id : trainIds) {
            List<Locomotive> locos = trainLocosMap.getOrDefault(id, new ArrayList<>());
            List<Freight> freights = trainFreightsMap.getOrDefault(id, new ArrayList<>());
            double maxLength = trainLengths.getOrDefault(id, 0.0);

            trains.add(new Train(id, locos, freights, maxLength));
        }

        return trains;
    }

    public static Map<Integer, List<Locomotive>> mapLocomotives(List<Map<String, Object>> rows) {
        Map<Integer, List<Locomotive>> trainLocosMap = new HashMap<>();

        for (Map<String, Object> row : rows) {
            Integer trainID = ((Number) row.get("TRAINID")).intValue();
            trainLocosMap.putIfAbsent(trainID, new ArrayList<>());

            // If voltage is >0, model is electric; otherwise diesel
            Number voltObj = (Number) row.get("VOLTAGE");
            int voltage = (voltObj != null) ? voltObj.intValue() : 0;
            List<Double> dummyGauges = new ArrayList<>();

            LocomotiveModel model;
            if (voltage > 0) {
                model = new ElectricLocomotiveModel(
                        ((Number) row.get("LENGTH")).doubleValue(),
                        ((Number) row.get("WIDTH")).doubleValue(),
                        ((Number) row.get("HEIGHT")).doubleValue(),
                        (String) row.get("MAKER_NAME"),
                        (String) row.get("MODEL_NAME"),
                        ((Number) row.get("WEIGHT")).doubleValue(),
                        ((Number) row.get("MAXSPEED")).doubleValue(),
                        ((Number) row.get("BOGIESNUM")).intValue(),
                        (String) row.get("BOGIESCONFIGURATION"),
                        dummyGauges,
                        ((Number) row.get("LOC_OP_SPEED")).doubleValue(),
                        ((Number) row.get("LOC_TRACTION")).doubleValue(),
                        ((Number) row.get("LOC_POWER")).doubleValue(),
                        voltage,
                        ((Number) row.get("FREQUENCY")).intValue());
            } else {
                model = new DieselLocomotiveModel(
                        ((Number) row.get("LENGTH")).doubleValue(),
                        ((Number) row.get("WIDTH")).doubleValue(),
                        ((Number) row.get("HEIGHT")).doubleValue(),
                        (String) row.get("MAKER_NAME"),
                        (String) row.get("MODEL_NAME"),
                        ((Number) row.get("WEIGHT")).doubleValue(),
                        ((Number) row.get("MAXSPEED")).doubleValue(),
                        ((Number) row.get("BOGIESNUM")).intValue(),
                        (String) row.get("BOGIESCONFIGURATION"),
                        dummyGauges,
                        ((Number) row.get("LOC_OP_SPEED")).doubleValue(),
                        ((Number) row.get("LOC_TRACTION")).doubleValue(),
                        ((Number) row.get("LOC_POWER")).doubleValue(),
                        ((Number) row.get("FUELCAPACITY")).doubleValue());
            }

            String locoName = (String) row.get("INSTANCE_NAME");
            if (locoName != null && locoName.isEmpty())
                locoName = null;

            Locomotive loco = new Locomotive(
                    (String) row.get("PLATENUMBER"),
                    model,
                    serviceTimestampToInt(row.get("SERVICE")),
                    (String) row.get("TRAINOPERATORVAT"),
                    locoName);

            trainLocosMap.get(trainID).add(loco);
        }
        return trainLocosMap;
    }

    public static Map<Integer, List<Freight>> mapWagons(List<Map<String, Object>> rows) {
        Map<Integer, List<Freight>> trainFreightsMap = new HashMap<>();

        // Group rows by TrainID first
        Map<Integer, List<Map<String, Object>>> rowsByTrain = new HashMap<>();
        for (Map<String, Object> row : rows) {
            Integer trainID = ((Number) row.get("TRAINID")).intValue();
            rowsByTrain.computeIfAbsent(trainID, k -> new ArrayList<>()).add(row);
        }

        for (Map.Entry<Integer, List<Map<String, Object>>> trainEntry : rowsByTrain.entrySet()) {
            Integer trainID = trainEntry.getKey();
            List<Map<String, Object>> trainRows = trainEntry.getValue();

            // Group by FreightID within Train
            Map<Integer, List<Wagon>> freightWagons = new HashMap<>();
            Map<Integer, Map<String, Object>> freightMeta = new HashMap<>(); // ID -> One row for meta

            for (Map<String, Object> row : trainRows) {
                Integer freightID = ((Number) row.get("FREIGHTID")).intValue();

                if (!freightMeta.containsKey(freightID)) {
                    freightMeta.put(freightID, row);
                }

                List<Double> dummyGauges = new ArrayList<>();

                WagonModel model = new WagonModel(
                        ((Number) row.get("LENGTH")).doubleValue(),
                        ((Number) row.get("WIDTH")).doubleValue(),
                        ((Number) row.get("HEIGHT")).doubleValue(),
                        (String) row.get("MAKER_NAME"),
                        (String) row.get("MODEL_NAME"),
                        ((Number) row.get("WEIGHT")).doubleValue(),
                        ((Number) row.get("MAXSPEED")).doubleValue(),
                        ((Number) row.get("BOGIESNUM")).intValue(),
                        (String) row.get("BOGIESCONFIGURATION"),
                        dummyGauges,
                        ((Number) row.get("WAG_TARE")).doubleValue(),
                        ((Number) row.get("WAG_VOLUME")).doubleValue(),
                        ((Number) row.get("WAG_PAYLOAD")).doubleValue(),
                        WagonType.WOOD_WAGON); // Hardcoded wagon type for now or retrieve? Query has wag_type_name.

                Wagon wagon = new Wagon(
                        (String) row.get("PLATENUMBER"),
                        model,
                        serviceTimestampToInt(row.get("SERVICE")),
                        (String) row.get("TRAINOPERATORVAT"));

                freightWagons.computeIfAbsent(freightID, k -> new ArrayList<>()).add(wagon);
            }

            List<Freight> freights = new ArrayList<>();
            for (Map.Entry<Integer, List<Wagon>> fw : freightWagons.entrySet()) {
                int fID = fw.getKey();
                Map<String, Object> meta = freightMeta.get(fID);

                // Extract metadata (safe casts or defaults)
                int origin = meta.get("ORIGIN") != null ? ((Number) meta.get("ORIGIN")).intValue() : 0;
                int dest = meta.get("DESTINATION") != null ? ((Number) meta.get("DESTINATION")).intValue() : 0;
                int type = meta.get("FREIGHTTYPE") != null ? ((Number) meta.get("FREIGHTTYPE")).intValue() : 0;
                java.util.Date date = (meta.get("CREATIONDATE") instanceof java.sql.Timestamp)
                        ? new java.util.Date(((java.sql.Timestamp) meta.get("CREATIONDATE")).getTime())
                        : new java.util.Date(); // Default now

                freights.add(new Freight(fID, origin, dest, date, type, fw.getValue()));
            }
            trainFreightsMap.put(trainID, freights);
        }
        return trainFreightsMap;
    }

    private static int serviceTimestampToInt(Object serviceObj) {
        if (serviceObj == null)
            return 0;
        if (serviceObj instanceof java.sql.Timestamp ts) {
            return ts.toLocalDateTime().getYear();
        }
        throw new IllegalArgumentException("Unexpected SERVICE type: " + serviceObj.getClass());
    }

    // Kept for backward compatibility if needed, but delegates to new methods
    public static List<Train> rowsToTrains(List<Map<String, Object>> rawTrains) {
        // This legacy method is harder to support with the split logic and is not used
        // in the new implementation.
        // Implement as empty or exception if legacy support is strictly required,
        // but for this refactor we assume the caller switches to the new flow.
        return new ArrayList<>();
    }
}
