package ru.edu.campus.port;

import ru.edu.campus.external.LegacyTimetableApi;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Map;

public final class LegacyTimetableAdapter implements SchedulePort {
    private final LegacyTimetableApi api;

    public LegacyTimetableAdapter(LegacyTimetableApi api) {
        this.api = api;
    }

    @Override
    public boolean isBusy(String roomId, LocalDate date, LocalTime start, LocalTime end) {
        Map<String, String> occupied = api.loadBusyHours(date.toString());
        String text = occupied.getOrDefault(roomId, "");
        if (text.isBlank()) return false;
        for (String interval : text.split(";")) {
            String[] parts = interval.trim().split("-");
            LocalTime s = LocalTime.parse(parts[0]);
            LocalTime e = LocalTime.parse(parts[1]);
            if (overlap(start, end, s, e)) return true;
        }
        return false;
    }

    private boolean overlap(LocalTime aStart, LocalTime aEnd,
                            LocalTime bStart, LocalTime bEnd) {
        return aStart.isBefore(bEnd) && bStart.isBefore(aEnd);
    }
}