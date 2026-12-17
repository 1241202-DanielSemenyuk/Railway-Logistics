package repository;

import DTO.LineConnectionDTO;
import databaseMngt.QueryExecutor;

import java.util.List;

public class LineDBRepository {
    private final QueryExecutor queryExecutor;

    public LineDBRepository() {
        this.queryExecutor = QueryExecutor.getInstance();
    }

    public List<LineConnectionDTO> getAllSegments() {
        return queryExecutor.getAllSegments();
    }
}
