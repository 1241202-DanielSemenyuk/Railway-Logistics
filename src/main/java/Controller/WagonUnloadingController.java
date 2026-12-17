package Controller;

import model.Warehouse;
import repository.ItemRepository;
import repository.WagonRepository;
import repository.WarehouseRepository;

import java.util.ArrayList;
import java.util.List;

public class WagonUnloadingController {
    WarehouseRepository warehouseRepo = WarehouseRepository.getInstance();
    WagonRepository wagonRepo = WagonRepository.getInstance();

    public void unloadCargo(){

        warehouseRepo.unloadWagons(new ArrayList<>(wagonRepo.getAllWagons().values()));

    }
}
