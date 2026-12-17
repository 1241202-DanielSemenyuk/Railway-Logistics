package model;

public class OrderLine {
    private String orderId;
    private int lineNo;
    private String sku;
    private int qty;

    public OrderLine(String orderId, int lineNo, String sku, int qty) {
        this.orderId = orderId;
        this.lineNo = lineNo;
        this.sku = sku;
        this.qty = qty;
    }

    public OrderLine() {}

    public String getOrderId() {return orderId;}
    public int getLineNo() {return lineNo;}
    public String getSku() {return sku;}
    public int getQty() {return qty;}

    public void setLineNo(int lineNo) {
        this.lineNo = lineNo;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public void setQty(int qty) {
        this.qty = qty;
    }

    @Override
    public String toString() {
        return "OrderLine{" +
                "orderId='" + orderId + '\'' +
                ", lineNo=" + lineNo +
                ", sku='" + sku + '\'' +
                ", qty=" + qty +
                '}';
    }
}
