package ru.edu.campus;

import org.junit.jupiter.api.Test;
import ru.edu.campus.data.DemoData;
import ru.edu.campus.external.LegacyTimetableApi;
import ru.edu.campus.external.ModernTimetableApi;
import ru.edu.campus.model.BookingRequest;
import ru.edu.campus.model.EventType;
import ru.edu.campus.port.LegacyTimetableAdapter;
import ru.edu.campus.port.ModernTimetableAdapter;
import ru.edu.campus.port.SchedulePort;
import ru.edu.campus.service.BookingService;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ExtendedBookingServiceTest {
    private final LocalDate day = LocalDate.of(2026, 12, 1);

    private BookingRequest req(EventType type, int attendees, String start, String end) {
        return new BookingRequest(type, attendees, day,
            LocalTime.parse(start), LocalTime.parse(end), "Test Organizer");
    }

    // --- HYBRID ---

    @Test
    void hybridSelectsMinimalRoomWithProjectorAndVideo() {
        BookingService service = new BookingService(DemoData.rooms(),
            new LegacyTimetableAdapter(new LegacyTimetableApi()));
        assertEquals("A101", service.book(req(EventType.HYBRID, 25, "11:00", "12:00")).room().id());
    }

    @Test
    void hybridFallsBackWhenBestRoomIsBusy() {
        BookingService service = new BookingService(DemoData.rooms(),
            new LegacyTimetableAdapter(new LegacyTimetableApi()));
        // A101 занят 09:00–10:30 → выбирается E201
        assertEquals("E201", service.book(req(EventType.HYBRID, 25, "09:30", "10:00")).room().id());
    }

    // --- Источники расписания ---

    @Test
    void legacyAndModernApisProduceSameChoice() {
        BookingService legacy = new BookingService(DemoData.rooms(),
            new LegacyTimetableAdapter(new LegacyTimetableApi()));
        BookingService modern = new BookingService(DemoData.rooms(),
            new ModernTimetableAdapter(new ModernTimetableApi()));

        assertEquals(
            legacy.book(req(EventType.LECTURE, 25, "11:00", "12:00")).room().id(),
            modern.book(req(EventType.LECTURE, 25, "11:00", "12:00")).room().id()
        );
    }

    @Test
    void modernAdapterRespectsBusySlots() {
        BookingService modern = new BookingService(DemoData.rooms(),
            new ModernTimetableAdapter(new ModernTimetableApi()));
        // A101 занят 09:00–10:30 → LECTURE 09:30–10:00 идёт в E201
        assertEquals("E201", modern.book(req(EventType.LECTURE, 25, "09:30", "10:00")).room().id());
    }
}