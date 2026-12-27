package ru.edu.campus.port;

import ru.edu.campus.external.ModernTimetableApi;
import ru.edu.campus.external.ScheduleSlot;

import java.time.LocalDate;
import java.time.LocalTime;

public final class ModernTimetableAdapter implements SchedulePort {
    private final ModernTimetableApi api;

    public ModernTimetableAdapter(ModernTimetableApi api) {
        this.api = api;
    }

    @Override
    public boolean isBusy(String roomId, LocalDate date, LocalTime start, LocalTime end) {
        for (ScheduleSlot slot : api.occupiedSlots(date)) {
            if (slot.roomId().equals(roomId)
                    && overlap(start, end, slot.start(), slot.end())) {
                return true;
            }
        }
        return false;
    }

    private boolean overlap(LocalTime aStart, LocalTime aEnd,
                            LocalTime bStart, LocalTime bEnd) {
        return aStart.isBefore(bEnd) && bStart.isBefore(aEnd);
    }
}