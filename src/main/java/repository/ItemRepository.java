package repository;

import model.Item;
import model.Item;

import java.util.*;

public class ItemRepository implements Repository<Item> {

    private static  ItemRepository instance;

    private final Map<String,Item> items;

    private ItemRepository() {
        items = new HashMap<>();
    }

    public static ItemRepository getInstance() {
        if (instance == null) {
            synchronized (ItemRepository.class) {
                if (instance == null) {
                    instance = new ItemRepository();
                }
            }
        }
        return instance;
    }


    public Map<String, Item> getAllItems() {
        return new HashMap<>(items);
    }

    public Item getBySku(String sku) {
        for (Item item : items.values()) {
            if (item.getSku().equalsIgnoreCase(sku)) {
                return item;
            }
        }
        return null;
    }

    @Override
    public Item add(Item item) {
        items.put(item.getSku(),item);
        return item;
    }

    @Override
    public Item add(String[] parts) {
        Item obj = create(parts);
        return add(obj);
    }

    private double safeParseDouble(String s) {
        try {
            if (s != null && !s.trim().isEmpty()) return Double.parseDouble(s.trim());
        } catch (NumberFormatException ignored) {}
        return 0.0;
    }

    @Override
    public Item create(String[] parts) {
        String sku = parts.length > 0 ? parts[0] : null;
        String name = parts.length > 1 ? parts[1] : null;
        String category = parts.length > 2 ? parts[2] : null;
        String unit = parts.length > 3 ? parts[3] : null;
        double volume = parts.length > 4 ? safeParseDouble(parts[4]) : 0.0;
        double unitWeight = parts.length > 5 ? safeParseDouble(parts[5]) : 0.0;

        return new Item(
                sku,
                name,
                category,
                unit,
                volume,
                unitWeight
        );
    }

    @Override
    public void list(){
        for (Item i: items.values()){
            System.out.println(i.toString());
        }
    }

    public Item getItem(String sku) {
        return getBySku(sku);
    }

    public List<String> getItemsIDs(){
        return new ArrayList<>(items.keySet());
    }

    public String getSKUByID(String itemID){
        if (itemID == null) return null;
        // If the provided ID is already a SKU (map key), return it directly
        if (items.containsKey(itemID)) {
            return itemID;
        }
        // Otherwise, try to resolve by item name using equals()
        for(Item i: items.values()){
            if (i.getName() != null && i.getName().equals(itemID)){
                return i.getSku();
            }
        }
        return null;
    }
}
