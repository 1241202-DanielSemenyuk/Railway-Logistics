package Controller;

import model.Return;
import model.Warehouse;
import repository.ReturnRepository;
import repository.WarehouseRepository;
import service.QuarantineService;

import java.util.List;
import java.util.Map;

/**
 * The type Returned goods controller.
 */
public class ReturnedGoodsController {

    private final QuarantineService quarantineService;

    /**
     * Instantiates a new Returned goods controller.
     */
    public ReturnedGoodsController() {
        this.quarantineService = new QuarantineService();
    }

    /**
     * Process returned items.
     */
    public void processReturnedItems() {
        ReturnRepository returnRepo = ReturnRepository.getInstance();
        WarehouseRepository warehouseRepo = WarehouseRepository.getInstance();

        Map<String, Return> returnedItems = returnRepo.getAllReturns();
        List<Warehouse> warehouses = warehouseRepo.getWarehouseList();

        String summary = quarantineService.processReturnedItems(returnedItems, warehouses);

        System.out.println(summary);
    }
}
