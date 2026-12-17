package model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * The type Return.
 */
public class Return {
    private String returnId;
    private String sku;
    private int qty;
    private String reason;
    private LocalDateTime date;
    private LocalDate expiryDate;
    private ReturnStatus status = ReturnStatus.PENDING;

    /**
     * Instantiates a new Return.
     *
     * @param returnId   the return id
     * @param sku        the sku
     * @param qty        the qty
     * @param reason     the reason
     * @param date       the date
     * @param expiryDate the expiry date
     */
    public Return(String returnId, String sku, int qty, String reason, LocalDateTime date, LocalDate expiryDate) {
        this.returnId = returnId;
        this.sku = sku;
        this.qty = qty;
        this.reason = reason;
        this.date = date;
        this.expiryDate = expiryDate;
        this.status = ReturnStatus.PENDING;
    }

    /**
     * Instantiates a new Return.
     */
    public Return(){}

    /**
     * Gets return id.
     *
     * @return the return id
     */
    public String getReturnId() { return returnId; }

    /**
     * Gets sku.
     *
     * @return the sku
     */
    public String getSku() { return sku; }

    /**
     * Gets qty.
     *
     * @return the qty
     */
    public int getQty() { return qty; }

    /**
     * Gets reason.
     *
     * @return the reason
     */
    public String getReason() { return reason; }

    /**
     * Gets date.
     *
     * @return the date
     */
    public LocalDateTime getDate() { return date; }

    /**
     * Gets expiry date.
     *
     * @return the expiry date
     */
    public LocalDate getExpiryDate() { return expiryDate; }

    /**
     * Gets status.
     *
     * @return the status
     */
    public ReturnStatus getStatus() { return status; }

    /**
     * Sets return id.
     *
     * @param returnId the return id
     */
    public void setReturnId(String returnId) {
        this.returnId = returnId;
    }

    /**
     * Sets sku.
     *
     * @param sku the sku
     */
    public void setSku(String sku) {
        this.sku = sku;
    }

    /**
     * Sets qty.
     *
     * @param qty the qty
     */
    public void setQty(int qty) {
        this.qty = qty;
    }

    /**
     * Sets reason.
     *
     * @param reason the reason
     */
    public void setReason(String reason) {
        this.reason = reason;
    }

    /**
     * Sets date.
     *
     * @param date the date
     */
    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    /**
     * Sets expiry date.
     *
     * @param expiryDate the expiry date
     */
    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    /**
     * Sets status.
     *
     * @param status the status
     */
    public void setStatus(ReturnStatus status) { this.status = status; }

    /**
     * Flag as unusable.
     */
    public void flagAsUnusable() {
        this.status=ReturnStatus.UNUSABLE;
    }

    /**
     * Flag as usable.
     */
    public void flagAsUsable() {
        this.status=ReturnStatus.USABLE;
    }



    @Override
    public String toString() {
        return "Return{" +
                "returnId='" + returnId + '\'' +
                ", sku='" + sku + '\'' +
                ", qty=" + qty +
                ", reason='" + reason + '\'' +
                ", date=" + date +
                ", expiryDate=" + expiryDate +
                ", status=" + status +
                '}';
    }
}
