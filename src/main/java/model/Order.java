package model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Order {
    private String orderId;
    private LocalDateTime dueDate;
    private int priority;

    public Order(String orderId, LocalDateTime dueDate, int priority) {
        this.orderId = orderId;
        this.dueDate = dueDate;
        this.priority = priority;
    }

    public Order() {}

    public String getOrderId() { return orderId; }
    public LocalDateTime getDueDate() { return dueDate; }
    public String getDueDateStr() { return dueDate.toString(); }
    public int getPriority() { return priority; }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public void setDueDate(LocalDateTime dueDate) {
        this.dueDate = dueDate;
    }

    public void setPriority(int priority) {
        this.priority = priority;
    }

    @Override
    public String toString() {
        return "Order{" +
                "orderId='" + orderId + '\'' +
                ", dueDate=" + dueDate +
                ", priority=" + priority +
                '}';
    }
}
