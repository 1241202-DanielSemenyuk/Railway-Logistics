package validation;

import model.Warehouse;
import repository.*;

public enum CSVColumns {

    WAREHOUSE("src/main/java/resources/bays.csv",4, new WarehouseValidator(), WarehouseRepository.getInstance()),
    ITEM("src/main/java/resources/items.csv", 6, new ItemValidator(), ItemRepository.getInstance()),
    ORDER("src/main/java/resources/orders.csv", 3, new OrderValidator(), OrderRepository.getInstance()),
    ORDER_LINES("src/main/java/resources/order_lines.csv", 4, new OrderLineValidator(ItemRepository.getInstance(), OrderRepository.getInstance()), OrderLineRepository.getInstance()),
    WAGON("src/main/java/resources/wagons.csv", 6, new WagonValidator(ItemRepository.getInstance()), WagonRepository.getInstance()),
    RETURN("src/main/java/resources/returns.csv", 6, new ReturnValidator(ItemRepository.getInstance()), ReturnRepository.getInstance()),
    STATIONS_EUROPE("src/main/java/resources/train_stations_europe.csv",9, new StationValidator(), StationRepository.getInstance());

    private final String filePath;
    private final int expectedColumns;
    private final Validation<?> validator;
    private final Repository<?> repository;

    CSVColumns(String filePath, int expectedColumns, Validation<?> validator, Repository<?> repository) {
        this.filePath = filePath;
        this.expectedColumns = expectedColumns;
        this.validator = validator;
        this.repository = repository;
    }

    public String getFilePath() {
        return filePath;
    }

    public int getExpectedColumns() {
        return expectedColumns;
    }

    public Validation<?> getValidator() {
        return validator;
    }

    public Repository<?> getRepository() {
        return repository;
    }
}
