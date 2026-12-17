package repository;

import model.OrderLine;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OrderLineRepository implements Repository<OrderLine> {

    private static OrderLineRepository instance;

    private final Map<String,List<OrderLine>> orderLines;

    private OrderLineRepository() { orderLines = new HashMap<>(); }

    public static OrderLineRepository getInstance() {
        if (instance == null) {
            synchronized (OrderLineRepository.class) {
                if (instance == null) {
                    instance = new OrderLineRepository();
                }
            }
        }
        return instance;
    }

    public OrderLine add(OrderLine orderLine) {
        String id = orderLine.getOrderId();

        if( orderLines.containsKey(id)){
            orderLines.get(id).add(orderLine);
        }else{
            List<OrderLine> newList = new ArrayList<>();
            newList.add(orderLine);
            orderLines.put(id,newList);
        }

        return orderLine;
    }

    @Override
    public OrderLine add(String[] parts) {
        OrderLine obj = create(parts);
        return add(obj);
    }

    private int safeParseInt(String s) {
        try {
            if (s != null && !s.trim().isEmpty()) return Integer.parseInt(s.trim());
        } catch (NumberFormatException ignored) {}
        return 0;
    }

    @Override
    public OrderLine create(String[] parts) {
        String orderId = parts.length > 0 ? parts[0] : null;
        int lineNo = parts.length > 1 ? safeParseInt(parts[1]) : 0;
        String sku = parts.length > 2 ? parts[2] : null;
        int qty = parts.length > 3 ? safeParseInt(parts[3]) : 0;
        return new OrderLine(orderId, lineNo, sku, qty);
    }


    public Map<String,List<OrderLine>> getAllOrderLines() {
        return new HashMap<>(orderLines);
    }

    public List<OrderLine> getOrderLinesByOrderId(String orderId) {
       if(orderLines.containsKey(orderId)){
           return new ArrayList<OrderLine>(orderLines.get(orderId));
       }else{
           System.out.println("Order Id " + orderId + "does not exist!");
           return null;
       }
    }

    public OrderLine findByOrderIdAndLineNo(String orderId, int lineNo) {
        if (orderLines.containsKey(orderId)) {
            for (OrderLine o : orderLines.get(orderId)) {
                if (o.getLineNo() == lineNo) {
                    return o;
                }
            }
            System.out.println("Line number " + lineNo + " not found for order " + orderId);
        } else {
            System.out.println("The order line you are searching for does not exist!");
        }
        return null;
    }



    public void clear() {
        orderLines.clear();
    }



    @Override
    public void list(){
        for (String id : orderLines.keySet()) {
            System.out.println("OrderLine id: " + id);
            for(OrderLine o : orderLines.get(id)){
                System.out.println(o.toString());
            }
        }
    }
}
