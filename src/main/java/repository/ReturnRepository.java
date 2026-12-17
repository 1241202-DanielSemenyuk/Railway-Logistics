package repository;

import model.Item;
import model.Return;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The type Return repository.
 */
public class ReturnRepository implements Repository<Return> {

    private static ReturnRepository instance;

    private final Map<String,Return> returns;

    private ReturnRepository() {
        returns = new HashMap<>();
    }


    
    /**
     * Gets instance.
     *
     * @return the instance
     */
    public static ReturnRepository getInstance() {
        if (instance == null) {
            synchronized (ReturnRepository.class) {
                if (instance == null) {
                    instance = new ReturnRepository();
                }
            }
        }
        return instance;
    }


    /**
     * Gets all returns.
     *
     * @return the all returns
     */
    public Map<String,Return> getAllReturns() {
        return new HashMap<>(returns);
    }


    /**
     * Gets return.
     *
     * @param returnId the return id
     * @return the return
     */
    public Return getReturn(String returnId) {
        return returns.get(returnId);
    }

    @Override
    public Return add(Return r) {

        String returnId = r.getReturnId();

        if (!returns.containsKey(returnId)) {
            returns.put(returnId, r);
        }


        return r;
    }

    @Override
    public Return add(String[] parts) {
        Return obj = create(parts);
        return add(obj);
    }

    private int safeParseInt(String s) {
        try {
            if (s != null && !s.trim().isEmpty()) return Integer.parseInt(s.trim());
        } catch (NumberFormatException ignored) {}
        return 0;
    }

    private LocalDate safeParseDate(String s) {
        try {
            if (s != null && !s.trim().isEmpty()) return LocalDate.parse(s.trim());
        } catch (DateTimeParseException ignored) {}
        return null;
    }

    private LocalDateTime safeParseDateTime(String s) {
        try {
            if (s != null && !s.trim().isEmpty()) return LocalDateTime.parse(s.trim());
        } catch (DateTimeParseException ignored) {}
        return null;
    }

    @Override
    public Return create(String[] parts) {
        LocalDate expiryDate = parts.length > 5 ? safeParseDate(parts[5]) : null;
        LocalDateTime timestamp = parts.length > 4 ? safeParseDateTime(parts[4]) : null;
        int qty = parts.length > 2 ? safeParseInt(parts[2]) : 0;

        return new Return(
                parts.length > 0 ? parts[0] : null, // returnId
                parts.length > 1 ? parts[1] : null, // sku
                qty, // qty (0 if invalid)
                parts.length > 3 ? parts[3] : null, // reason
                timestamp, // may be null; validator will report
                expiryDate // may be null
        );
    }

    @Override
    public void list(){
        for (Return r: returns.values()) {
            System.out.println(r.toString());
        }
    }

    public void clear() {
        returns.clear();
    }

}

