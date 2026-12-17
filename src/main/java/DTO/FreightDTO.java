package DTO;

import java.util.Date;

/**
 * Data Transfer Object for Freight entities.
 * Used to transfer freight data from the database to the application.
 */
public class FreightDTO {

    private int freightID;
    private int originId;
    private int destinationId;
    private Date creationDate;
    private int freightType;

    public FreightDTO(int freightID, int originId, int destinationId, Date creationDate, int freightType) {
        this.freightID = freightID;
        this.originId = originId;
        this.destinationId = destinationId;
        this.creationDate = creationDate;
        this.freightType = freightType;
    }

    public int getFreightID() {
        return freightID;
    }

    public int getOriginId() {
        return originId;
    }

    public int getDestinationId() {
        return destinationId;
    }

    public Date getCreationDate() {
        return creationDate;
    }

    public int getFreightType() {
        return freightType;
    }

    @Override
    public String toString() {
        return "Freight: Identification:" + freightID + " originId=" + originId + ", destinationId="
                + destinationId + ", creationDate=" + creationDate + ", freightType=" + freightType;
    }
}
