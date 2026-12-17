package model.RailwaySystem.Schedule;

import model.RailwaySystem.Segment;
import model.RailwaySystem.Siding;
import model.RollingStock.Train;
import java.time.LocalDateTime;
import java.util.*;

public class TrackRegistry {

    // Ocupação das Linhas ao nível de Segmento (Sinais)
    // Key: Segment (object), Value: Timeline
    private final Map<Segment, TreeMap<LocalDateTime, Reservation>> segmentOccupancy;
    // Ocupação Específica dos Sidings (que também são segmentos especializados, mas
    // mantemos separados se útil)
    private final Map<Siding, TreeMap<LocalDateTime, Reservation>> sidingOccupancy;

    private static TrackRegistry instance;

    private TrackRegistry() {
        this.segmentOccupancy = new HashMap<>();
        this.sidingOccupancy = new HashMap<>();
    }

    public static synchronized TrackRegistry getInstance() {
        if (instance == null)
            instance = new TrackRegistry();
        return instance;
    }

    public static void reset() {
        instance = null;
    }

    public static class Reservation {
        LocalDateTime startTime;
        LocalDateTime endTime;
        Train train;

        public Reservation(LocalDateTime startTime, LocalDateTime endTime, Train train) {
            this.startTime = startTime;
            this.endTime = endTime;
            this.train = train;
        }

        public LocalDateTime getStartTime() {
            return startTime;
        }

        public LocalDateTime getEndTime() {
            return endTime;
        }

        public Train getTrain() {
            return train;
        }
    }

    // --- MÉTODOS DE SEGMENTO (Nível Sinal) ---

    public Reservation getSegmentConflict(Segment segment, LocalDateTime start, LocalDateTime end) {
        return checkConflict(segmentOccupancy, segment, start, end);
    }

    public void bookSegment(Segment segment, LocalDateTime start, LocalDateTime end, Train train) {
        segmentOccupancy.computeIfAbsent(segment, k -> new TreeMap<>())
                .put(start, new Reservation(start, end, train));
    }

    // --- NOVOS MÉTODOS DE SIDING ---

    /**
     * Verifica se um Siding específico está ocupado num intervalo.
     */
    public Reservation getSidingConflict(Siding siding, LocalDateTime start, LocalDateTime end) {
        return checkConflict(sidingOccupancy, siding, start, end);
    }

    /**
     * Reserva um Siding específico.
     */
    public void bookSiding(Siding siding, LocalDateTime start, LocalDateTime end, Train train) {
        sidingOccupancy.computeIfAbsent(siding, k -> new TreeMap<>())
                .put(start, new Reservation(start, end, train));
    }

    // --- UTILITÁRIOS ---

    public void removeReservation(Train train) {
        // Remove de Segmentos
        for (TreeMap<LocalDateTime, Reservation> timeline : segmentOccupancy.values()) {
            timeline.entrySet().removeIf(e -> e.getValue().train.equals(train));
        }
        // Remove de Sidings (Importante para libertar o recurso)
        for (TreeMap<LocalDateTime, Reservation> timeline : sidingOccupancy.values()) {
            timeline.entrySet().removeIf(e -> e.getValue().train.equals(train));
        }
    }

    // Helper genérico para evitar duplicação de código de verificação de conflito
    private <K> Reservation checkConflict(Map<K, TreeMap<LocalDateTime, Reservation>> map, K key, LocalDateTime start,
            LocalDateTime end) {
        TreeMap<LocalDateTime, Reservation> timeline = map.computeIfAbsent(key, k -> new TreeMap<>());

        Map.Entry<LocalDateTime, Reservation> floor = timeline.floorEntry(start);
        if (floor != null && floor.getValue().endTime.isAfter(start)) {
            return floor.getValue();
        }

        Map.Entry<LocalDateTime, Reservation> ceiling = timeline.ceilingEntry(start);
        if (ceiling != null && ceiling.getKey().isBefore(end)) {
            return ceiling.getValue();
        }
        return null;
    }
}