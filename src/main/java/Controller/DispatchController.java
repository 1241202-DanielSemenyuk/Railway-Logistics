package Controller;

import model.Warehouse;
import repository.ItemRepository;
import repository.WagonRepository;
import repository.WarehouseRepository;

import java.util.ArrayList;
import java.util.List;

public class DispatchController {
    WarehouseRepository warehouseRepo = WarehouseRepository.getInstance();
    ItemRepository itemRepo = ItemRepository.getInstance();

    //returning the id´s so the UI class doesnt deal with objects
    public List<String> getWarehouses() { return warehouseRepo.getWarehousesIDs();}

    public List<String> getItems() { return itemRepo.getItemsIDs();}

    public void dispatchItem(String warehouseID, String itemID, int quantity){
        Warehouse w = warehouseRepo.getWarehouse(warehouseID);
        String sku = itemRepo.getSKUByID(itemID);

        w.dispatchItem(sku,quantity);
    }
}
