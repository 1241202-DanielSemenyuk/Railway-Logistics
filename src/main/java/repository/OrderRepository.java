package repository;

import model.Order;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OrderRepository implements Repository<Order> {

    private static  OrderRepository instance;


    private final Map<String,Order> orders;


    private OrderRepository() {
        orders = new HashMap<>();
    }


    public static OrderRepository getInstance() {
        if (instance == null) {
            synchronized (OrderRepository.class) {
                if (instance == null) {
                    instance = new OrderRepository();
                }
            }
        }
        return instance;
    }

    public Map<String,Order> getAllOrders() {
        return new HashMap<>(orders);
    }


    public Order getOrder(String id) {
        return orders.get(id);
    }


    @Override
    public Order add(Order order) {

        String orderId = order.getOrderId();

        if(!orders.containsKey(orderId)){
            orders.put(orderId,order);
        }

        return order;
    }

    @Override
    public Order add(String[] parts) {
        Order obj = create(parts);
        return add(obj);
    }

    private int safeParseInt(String s) {
        try {
            if (s != null && !s.trim().isEmpty()) return Integer.parseInt(s.trim());
        } catch (NumberFormatException ignored) {}
        return 0;
    }

    private LocalDateTime safeParseDateTime(String s) {
        try {
            if (s != null && !s.trim().isEmpty()) return LocalDateTime.parse(s.trim());
        } catch (DateTimeParseException ignored) {}
        return null;
    }

    @Override
    public Order create(String[] parts) {
        String orderId = parts.length > 0 ? parts[0] : null;
        LocalDateTime dueDate = parts.length > 1 ? safeParseDateTime(parts[1]) : null;
        int priority = parts.length > 2 ? safeParseInt(parts[2]) : 0;
        return new Order(orderId, dueDate, priority);
    }

    @Override
    public void list(){
        for (Order o : orders.values()) {
            System.out.println(o);
        }
    }

    public List<Order> getProcessedOrders() {
        List<Order> processedOrders = new ArrayList<>(orders.values());
        processedOrders.sort(new Utilities.OrderComparator());
        return processedOrders;
    }
}
