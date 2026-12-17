package Controller;

import repository.WarehouseRepository;

public class RelocationController {
    WarehouseRepository warehouseRepo = WarehouseRepository.getInstance();

    public void relocateStock(){
        warehouseRepo.relocateStock();
    }
}
