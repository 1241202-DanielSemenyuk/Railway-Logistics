package repository;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import model.RollingStock.RollingStock;

public final class RollingStockRepository {

    private static RollingStockRepository instance;
    private Map<String, RollingStock> rollingStocks;


    private RollingStockRepository() {
        this.rollingStocks = new HashMap<>();
    }

    public static RollingStockRepository getInstance() {
        if (instance == null) {
            instance = new RollingStockRepository();
        }
        return instance;
    }


    public RollingStock getRollingStockByNumber(String number) {
        if (rollingStocks.containsKey(number)) {
            return rollingStocks.get(number);
        }
        return null;
    }
}
