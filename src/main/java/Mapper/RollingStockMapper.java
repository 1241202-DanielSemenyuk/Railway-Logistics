package Mapper;

import DTO.RollingStockDTO;
import model.RollingStock.RollingStock;
import model.RollingStock.RollingStockModel.RollingStockModel;
import repository.RollingStockRepository;

public class RollingStockMapper {

    public static RollingStockDTO toRollingStockDTO(RollingStock rollingStock) {
        String ownerVat = rollingStock.getOwnerVat();
        RollingStockModel model = rollingStock.getModel();
        int service = rollingStock.getService();
        String number = rollingStock.getNumber();

        return new RollingStockDTO(ownerVat,model,service,number);
    }

    public static RollingStock fromRollingStockDTO(RollingStockDTO rollingStockDTO) {
        return RollingStockRepository.getInstance().getRollingStockByNumber(rollingStockDTO.number);
    }
}
