package Utilities;

import model.Order;

import java.util.Comparator;

public class OrderComparator implements Comparator<Order> {
    @Override
    public int compare(Order order1, Order order2) {

        int comparePriority = Integer.compare(order1.getPriority(), order2.getPriority());
        if (comparePriority != 0) return comparePriority;

        comparePriority = order1.getDueDate().compareTo(order2.getDueDate());
        if (comparePriority != 0) return comparePriority;

        return order1.getOrderId().compareTo(order2.getOrderId());

    }
}
