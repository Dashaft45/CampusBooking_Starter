package ru.edu.campus.port;

import java.time.LocalDate;
import java.time.LocalTime;

public interface SchedulePort {
    boolean isBusy(String roomId, LocalDate date, LocalTime start, LocalTime end);
}