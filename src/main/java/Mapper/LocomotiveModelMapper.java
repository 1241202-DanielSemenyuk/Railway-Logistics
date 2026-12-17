package Mapper;

import DTO.DieselLocomotiveModelDTO;
import DTO.ElectricLocomotiveModelDTO;
import DTO.LocomotiveDTO;
import model.RollingStock.RollingStockModel.LocomotiveModel.DieselLocomotiveModel;
import model.RollingStock.RollingStockModel.LocomotiveModel.ElectricLocomotiveModel;
import model.RollingStock.RollingStockModel.LocomotiveModel.LocomotiveModel;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class LocomotiveModelMapper {


    public static LocomotiveDTO toDTO(LocomotiveModel model) {
        if (model instanceof ElectricLocomotiveModel electricModel) {
            return new ElectricLocomotiveModelDTO(
                    electricModel.getDimensions(),
                    electricModel.getMaker(),
                    electricModel.getModel(),
                    electricModel.getWeight(),
                    electricModel.getMaxSpeed(),
                    electricModel.getBogies(),
                    electricModel.getGauges(),
                    electricModel.getRollingStockType(),
                    electricModel.getTraction(),
                    electricModel.getOperationalSpeed(),
                    electricModel.getPower(),
                    electricModel.getFrequency(),
                    electricModel.getVoltage()
            );
        } else if (model instanceof DieselLocomotiveModel dieselModel) {
            return new DieselLocomotiveModelDTO(
                    dieselModel.getDimensions(),
                    dieselModel.getMaker(),
                    dieselModel.getModel(),
                    dieselModel.getWeight(),
                    dieselModel.getMaxSpeed(),
                    dieselModel.getBogies(),
                    dieselModel.getGauges(),
                    dieselModel.getRollingStockType(),
                    dieselModel.getTraction(),
                    dieselModel.getOperationalSpeed(),
                    dieselModel.getPower(),
                    dieselModel.getFuelCapacity()
            );
        } else {
            throw new IllegalArgumentException("Unknown LocomotiveModel type: " + model.getClass());
        }
    }


    public static List<LocomotiveDTO> toDTO(List<LocomotiveModel> models) {
        List<LocomotiveDTO> list = new ArrayList<>();
        for (LocomotiveModel model : models) {
            list.add(toDTO(model));
        }
        return list;
    }

    public static LocomotiveModel fromDTO(LocomotiveDTO dto) {
        if (dto instanceof ElectricLocomotiveModelDTO electricDTO) {
            return new ElectricLocomotiveModel(
                    electricDTO.dimensions.getLength(),
                    electricDTO.dimensions.getWidth(),
                    electricDTO.dimensions.getHeight(),
                    electricDTO.maker,
                    electricDTO.model,
                    electricDTO.weight,
                    electricDTO.maxSpeed,
                    electricDTO.bogies.getBogiesNum(),
                    electricDTO.bogies.getConfiguration(),
                    new ArrayList<>(electricDTO.gauges),
                    electricDTO.operationalSpeed,
                    electricDTO.traction,
                    electricDTO.power,
                    electricDTO.voltage,
                    electricDTO.frequency
            );
        } else if (dto instanceof DieselLocomotiveModelDTO dieselDTO) {
            return new DieselLocomotiveModel(
                    dieselDTO.dimensions.getLength(),
                    dieselDTO.dimensions.getWidth(),
                    dieselDTO.dimensions.getHeight(),
                    dieselDTO.maker,
                    dieselDTO.model,
                    dieselDTO.weight,
                    dieselDTO.maxSpeed,
                    dieselDTO.bogies.getBogiesNum(),
                    dieselDTO.bogies.getConfiguration(),
                    new ArrayList<>(dieselDTO.gauges),
                    dieselDTO.operationalSpeed,
                    dieselDTO.traction,
                    dieselDTO.power,
                    dieselDTO.fuelCapacity
            );
        } else {
            throw new IllegalArgumentException("Unknown DTO type: " + dto.getClass());
        }
    }

    public static List<LocomotiveModel> fromDTO(List<LocomotiveDTO> dtos) {
        List<LocomotiveModel> models = new ArrayList<>();
        for (LocomotiveDTO dto : dtos) {
            models.add(fromDTO(dto));
        }
        return models;
    }

    public static List<LocomotiveModel> fromRawData(List<Map<String, Object>> rawDataList) {
        List<LocomotiveModel> models = new ArrayList<>();

        for (Map<String, Object> row : rawDataList) {
            try {
                String type = (String) row.get("LOCOMOTIVE_TYPE");



                double length = ((Number) row.get("LENGTH")).doubleValue();
                double height = ((Number) row.get("HEIGHT")).doubleValue();
                double width = row.get("WIDTH") != null ? ((Number) row.get("WIDTH")).doubleValue() : 0.0;

                String modelName = (String) row.get("MODEL");
                double weight    = ((Number) row.get("WEIGHT")).doubleValue();
                int maxSpeed     = ((Number) row.get("MAXSPEED")).intValue();

                double opSpeed   = ((Number) row.get("OPERATIONALSPEED")).doubleValue();
                double traction  = ((Number) row.get("TRACTION")).doubleValue();
                int power        = ((Number) row.get("POWER")).intValue();

                String maker = row.get("MAKER").toString();
                int bogiesNum =  ((Number) row.get("BOGIESNUM")).intValue();
                String bogiesConfig = row.get("BOGIESCONFIGURATION").toString();

                ArrayList<Double> allGauges = new ArrayList<>();
                Object gaugeObj = row.get("GAUGE");

                System.out.println("Tipo do Row: " + row.getClass().getSimpleName());
                System.out.println("Tipo do Row[\"GAUGE\"]: " + row.get("GAUGE").getClass().getSimpleName());

                System.out.println("Tipo do gaugeObj: " + gaugeObj.getClass().getSimpleName());

                if (gaugeObj instanceof ArrayList<?>) {
                    for (Object o : (List<?>) gaugeObj) {
                        System.out.println("Tipo do O: " + o.getClass().getSimpleName());
                        if (o instanceof Double d) {
                            allGauges.add(d);
                        } else if (o instanceof Number n) {
                            allGauges.add(n.doubleValue());
                        }
                    }
                }


                if ("Electric".equalsIgnoreCase(type)) {
                    int voltage   = row.get("VOLTAGE") != null ? ((Number) row.get("VOLTAGE")).intValue() : 0;
                    int frequency = row.get("FREQUENCY") != null ? ((Number) row.get("FREQUENCY")).intValue() : 0;

                    models.add(new ElectricLocomotiveModel(
                            length, width, height, maker, modelName, weight, maxSpeed,
                            bogiesNum, bogiesConfig, allGauges,
                            opSpeed, traction, power, voltage, frequency
                    ));

                } else if ("Diesel".equalsIgnoreCase(type)) {
                    double fuel = row.get("FUELCAPACITY") != null ? ((Number) row.get("FUELCAPACITY")).doubleValue() : 0.0;

                    models.add(new DieselLocomotiveModel(
                            length, width, height, maker, modelName, weight, maxSpeed,
                            bogiesNum, bogiesConfig, allGauges,
                            opSpeed, traction, power, fuel
                    ));
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return models;
    }
}
