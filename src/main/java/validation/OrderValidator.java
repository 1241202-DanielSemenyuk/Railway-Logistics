package validation;

import model.Order;

public class OrderValidator extends Validation<Order> {
    @Override
    public void validate(Order order){
        // required
        validateNotEmpty(order.getOrderId(), "orderId", order.getOrderId());
        if(!order.getOrderId().matches("ORD\\d{5}"))
            errorReporter.reportError("Invalid orderId format: " + order.getOrderId());
        // not null
        validateNotNull(order.getDueDate(), "dueDate", order.getOrderId());
        // positive
        validatePositiveNumber(order.getPriority(), "priority", order.getOrderId());
    }
}
