package validation;

import model.OrderLine;
import repository.ItemRepository;
import repository.OrderRepository;

public class OrderLineValidator extends Validation<OrderLine> {
    private final ItemRepository itemRepository;
    private final OrderRepository orderRepository;

    public OrderLineValidator(ItemRepository itemRepository, OrderRepository orderRepository) {
        this.itemRepository = itemRepository;
        this.orderRepository = orderRepository;
    }


    @Override
    public void validate(OrderLine orderLine) {
        //required
        validateNotEmpty(orderLine.getOrderId(), "orderId", orderLine.getOrderId() + "-" + orderLine.getLineNo());
        if(!orderLine.getOrderId().matches("ORD\\d{5}"))
            errorReporter.reportError("Invalid orderId format: " + orderLine.getOrderId());
        validateNotEmpty(orderLine.getSku(), "SKU", orderLine.getOrderId() + "-" + orderLine.getLineNo());
        // positive
        validatePositiveNumber(orderLine.getLineNo(), "lineNo", orderLine.getOrderId() + "-" + orderLine.getLineNo());
        validatePositiveNumber(orderLine.getQty(), "quantity", orderLine.getOrderId() + "-" + orderLine.getLineNo());
        // exists
        if (orderRepository.getOrder(orderLine.getOrderId()) == null) {
            errorReporter.reportError("Unknown orderId '" + orderLine.getOrderId() + "' in order line: " +
                    orderLine.getOrderId() + "-" + orderLine.getLineNo());
        } //order
        if (itemRepository.getItem(orderLine.getSku()) == null) {
            errorReporter.reportError("Unknown SKU '" + orderLine.getSku() + "' in order line: " +
                    orderLine.getOrderId() + "-" + orderLine.getLineNo());
        } //sku
    }
}

