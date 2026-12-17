package model.RailwaySystem.Schedule;

import java.time.LocalDateTime;

public enum ScheduleStatus {
    NO_DELAY,
    WAITED_ON_STATION, // Esperou na estação anterior para a linha libertar
    USED_SIDING        // Usou o siding neste segmento para cruzamento
}
