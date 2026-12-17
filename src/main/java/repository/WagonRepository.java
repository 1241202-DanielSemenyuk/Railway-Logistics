package repository;

import model.Box;
import model.Item;
import model.Wagon;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WagonRepository implements Repository<Wagon> {

    private static  WagonRepository instance;

    private final Map<String,Wagon> wagons;

    private WagonRepository() {
        wagons = new HashMap<>();
    }

    public static WagonRepository getInstance() {
        if (instance == null) {
            synchronized (WagonRepository.class) {
                if (instance == null) {
                    instance = new WagonRepository();
                }
            }
        }
        return instance;
    }

    public HashMap<String,Wagon> getAllWagons() {
        return new HashMap<>(wagons);
    }

    public void removeWagon(String wagonID) {
        wagons.remove(wagonID);
    }

    public Wagon getWagon(String id) {
        return wagons.get(id);
    }


    @Override
    public Wagon add(Wagon wagon) {
        String wagonId = wagon.getWagonId();
        Wagon existing = wagons.get(wagonId);
        if (existing == null) {
            wagons.put(wagonId, wagon);
            return wagon;
        }
        for (Box b : wagon.getBoxes().values()) {
            existing.add(b);
        }
        return existing;
    }

    @Override
    public Wagon add(String[] parts) {
        return create(parts);
    }

    @Override
    public Wagon create(String[] parts) {
        String wagonID = parts[0];
        Wagon w = new Wagon(wagonID);
        w.add(parts);
        return w;
    }

    @Override
    public void list(){
        for (Wagon w: wagons.values()) {
            System.out.println("Wagon " + w.getWagonId() + ":");
            w.list();
        }
    }
}
