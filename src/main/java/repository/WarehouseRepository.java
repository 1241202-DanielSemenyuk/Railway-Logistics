package repository;

import model.Bay;
import model.Box;
import model.Wagon;
import model.Warehouse;

import java.util.*;

public class WarehouseRepository implements Repository<Warehouse> {

    private static WarehouseRepository instance;

    Map<String, Warehouse> warehouseMap;

    private WarehouseRepository(){
        warehouseMap = new HashMap<>();
    }

    public static WarehouseRepository getInstance() {
        if (instance == null) {
            synchronized (WarehouseRepository.class) {
                if (instance == null) {
                    instance = new WarehouseRepository();
                }
            }
        }

        return instance;
    }
    @Override
    public Warehouse add(Warehouse warehouse) {
        String id = warehouse.getWarehouseID();
        Warehouse existing = warehouseMap.get(id);
        if (existing == null) {
            warehouseMap.put(id, warehouse);
            return warehouse;
        }
        for (Bay bay : warehouse.getBays()) {
            var coord = bay.getCoordinates();
            existing.addBay(coord.getAisleNum(), coord.getBayNum(), bay.getCapacityBoxes());
        }
        return existing;
    }

    @Override
    public Warehouse add(String[] parts) {
        return create(parts);
    }

    private int safeParseInt(String s) {
        try {
            if (s != null && !s.trim().isEmpty()) return Integer.parseInt(s.trim());
        } catch (NumberFormatException ignored) {}
        return 0;
    }

    @Override
    public Warehouse create(String[] parts) {
        String rawId = (parts.length > 0 ? parts[0] : null);
        String digits = (rawId == null) ? "" : rawId.replaceAll("\\D", "");
        if (digits.isEmpty()) digits = "0";
        String warehouseID = "W" + digits;

        int aisle = parts.length > 1 ? safeParseInt(parts[1]) : 0;
        int bay = parts.length > 2 ? safeParseInt(parts[2]) : 0;
        int capacity = parts.length > 3 ? safeParseInt(parts[3]) : 0;
        Warehouse w = new Warehouse(warehouseID, aisle, bay, capacity);
        return w;
    }

    @Override
    public void list() {
        for(Warehouse w : warehouseMap.values()){
            System.out.println(w.toString());
        }
    }

    public List<String> getWarehousesIDs(){
        return new ArrayList<>(warehouseMap.keySet());
    }

    public Warehouse getWarehouse(String id){
        return warehouseMap.get(id);
    }

    public List<Warehouse> getWarehouses(){
        return new ArrayList<>(warehouseMap.values());
    }

    public void unloadWagons(List<Wagon> wagons) {
        List<Box> receivedBoxes = new LinkedList<>();

        for (Wagon wagon : wagons) {
            List<Box> boxes = wagon.unloadBoxes();
            receivedBoxes.addAll(boxes);

        }

        Collections.sort(receivedBoxes);

        for (Warehouse warehouse : warehouseMap.values()) {
            if (receivedBoxes.isEmpty()) return;
            receivedBoxes = warehouse.unloadBoxes(receivedBoxes);
        }


        if (!receivedBoxes.isEmpty()) {
            System.out.println("*** WARNING: Not all boxes could be unloaded! Remaining boxes:");
            for (Box leftover : receivedBoxes) {
                System.out.println(leftover);
            }
        }
        list();
    }

    public List<Bay> getAllBaysInOrder() {

        List<String> warehouseIDs = new ArrayList<>(warehouseMap.keySet());
        Collections.sort(warehouseIDs); //guarantees that is ordered by number

        List<Bay> result = new LinkedList<>();

        for(String id: warehouseIDs){
            Warehouse w = warehouseMap.get(id);

            List<Bay> bays = w.getBays(); //não esquecer que retorna um new ArrayList, não os próprios objs

            bays.sort(Comparator.comparing((Bay b) -> b.getCoordinates().getAisleNum()).thenComparing(b->b.getCoordinates().getBayNum()));

            result.addAll(bays);
        }
        return result;
    }

    public void relocateStock(){
        List<Bay> allBays = getAllBaysInOrder();
        boolean flag = false;
        Queue<Bay> freeBays = new LinkedList<>();

        for(Bay b: allBays) {
            if(b.getCurrentCapacity() != 0 && freeBays.isEmpty()){
                freeBays.add(b);
            }
            if(!freeBays.isEmpty()){
                Bay targetBay = freeBays.peek();
                if (freeBays.peek() == b) continue;
                List<Box> boxesToMove = b.moveBoxes(targetBay.getCurrentCapacity());
                targetBay.loadBoxes(boxesToMove);
                if(targetBay.getCurrentCapacity() == 0){
                    freeBays.poll();
                }
                flag = true;
            }

            if(b.getCurrentCapacity() != 0 && flag){
                freeBays.add(b);
            }
        }
        list();
    }

    public List<Warehouse> getWarehouseList() {
        return new ArrayList<>(warehouseMap.values());
    }
}
