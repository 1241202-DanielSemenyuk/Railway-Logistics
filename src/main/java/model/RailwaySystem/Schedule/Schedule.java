package model.RailwaySystem.Schedule;

import model.RollingStock.Train;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

public class Schedule {
    private final Map<Train, LinkedList<ScheduleEvent>> trainSchedules;
    private static final DateTimeFormatter DATE_TIME_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    public Schedule() {
        this.trainSchedules = new HashMap<>();
    }

    public void addEvent(Train train, ScheduleEvent event) {
        trainSchedules.computeIfAbsent(train, k -> new LinkedList<>()).add(event);
    }

    public void clearSchedule(Train train) {
        trainSchedules.remove(train);
    }

    public Map<Train, LinkedList<ScheduleEvent>> getTrainSchedules() {
        return trainSchedules;
    }

    public List<ScheduleEvent> getEventsFor(Train train) {
        return trainSchedules.get(train);
    }

    public ScheduleEvent getEvent(Train train, String stationName) {
        List<ScheduleEvent> events = trainSchedules.get(train);
        if (events == null)
            return null;
        for (ScheduleEvent e : events) {
            if (e.getStationName().equals(stationName))
                return e;
        }
        return null;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("\n╔══════════════════════════════════════════════════════════════╗\n");
        sb.append("║                   RAILWAY SCHEDULE REPORT                    ║\n");
        sb.append("╚══════════════════════════════════════════════════════════════╝\n");

        if (trainSchedules.isEmpty()) {
            sb.append("  [!] No schedules registered.\n");
            return sb.toString();
        }

        // Ordenar comboios por ID para consistência visual
        List<Train> sortedTrains = trainSchedules.keySet().stream()
                .sorted(Comparator.comparingInt(Train::getIdentifier))
                .collect(Collectors.toList());

        for (Train train : sortedTrains) {
            List<ScheduleEvent> events = trainSchedules.get(train);
            sb.append(String.format("\n🚂 TRAIN #%d (Route Stops: %d)\n", train.getIdentifier(), events.size()));
            sb.append("   ------------------------------------------------------------\n");
            sb.append(String.format("   %-20s | %-10s | %-10s | %-15s\n", "STATION", "ARRIVAL", "DEPART", "STATUS"));
            sb.append("   ------------------------------------------------------------\n");

            for (ScheduleEvent e : events) {
                sb.append(String.format("   %-20s | %-10s | %-10s | %s\n",
                        truncate(e.getStationName(), 20),
                        e.getArrivalTime().format(DATE_TIME_FMT),
                        e.getDepartureTime().format(DATE_TIME_FMT),
                        formatStatus(e.getStatus())));
            }
            sb.append("\n");
        }
        return sb.toString();
    }

    private String truncate(String str, int width) {
        if (str.length() > width)
            return str.substring(0, width - 3) + "...";
        return str;
    }

    private String formatStatus(ScheduleStatus status) {
        switch (status) {
            case NO_DELAY:
                return "✅ ON TIME";
            case WAITED_ON_STATION:
                return "⚠️ WAITED ST.";
            case USED_SIDING:
                return "🔁 SIDING";
            default:
                return status.toString();
        }
    }
}