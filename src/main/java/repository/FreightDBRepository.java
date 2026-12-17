package repository;

import DTO.FreightDTO;
import databaseMngt.QueryExecutor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class FreightDBRepository {
    private final QueryExecutor queryExecutor;
    private final List<FreightDTO> freightCache; // in-memory repo

    public FreightDBRepository() {
        this.queryExecutor = QueryExecutor.getInstance();
        this.freightCache = new ArrayList<>();
    }

    public List<FreightDTO> getPendingFreights() {
        return queryExecutor.getPendingFreights();
    }

    /**
     * Creates a new freight and stores it in the repository cache.
     */
    public int createFreight(int freightID, int originId, int destinationId, int freightType, Date creationDate) {
        int id = queryExecutor.createFreight(freightID, originId, destinationId, freightType, creationDate);
        if (id != -1) {
            FreightDTO dto = new FreightDTO(freightID, originId, destinationId,creationDate,freightType);
            freightCache.add(dto);
        }
        return id;
    }

    /**
     * Optional: return cached freights
     */
    public List<FreightDTO> getCachedFreights() {
        return new ArrayList<>(freightCache);
    }
}
