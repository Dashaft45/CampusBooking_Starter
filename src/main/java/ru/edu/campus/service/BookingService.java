package ru.edu.campus.service;

import ru.edu.campus.external.LegacyTimetableApi;
import ru.edu.campus.model.Booking;
import ru.edu.campus.model.BookingRequest;
import ru.edu.campus.model.EventType;
import ru.edu.campus.model.Room;
import ru.edu.campus.port.LegacyTimetableAdapter;
import ru.edu.campus.port.SchedulePort;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public final class BookingService {
    private final List<Room> rooms;
    private final SchedulePort schedule;
    private final Map<EventType, RoomSelectionStrategy> strategies;
    private final List<Booking> bookings = new ArrayList<>();
    private long nextId = 1;

    // Старый конструктор — сохранён для обратной совместимости с исходными тестами.
    public BookingService(List<Room> rooms, LegacyTimetableApi legacyApi) {
        this(rooms, new LegacyTimetableAdapter(legacyApi));
    }

    // Новый конструктор — принимает любой источник расписания через порт.
    public BookingService(List<Room> rooms, SchedulePort schedule) {
        this.rooms = List.copyOf(rooms);
        this.schedule = schedule;
        this.strategies = Map.of(
            EventType.LECTURE, new LectureStrategy(),
            EventType.EXAM, new ExamStrategy(),
            EventType.LAB, new LabStrategy(),
            EventType.HYBRID, new HybridStrategy()
        );
    }

    public Booking book(BookingRequest request) {
        RoomSelectionStrategy strategy = strategies.get(request.type());
        if (strategy == null) {
            throw new UnsupportedOperationException("Event type not supported: " + request.type());
        }

        List<Room> candidates = new ArrayList<>();
        for (Room room : rooms) {
            if (strategy.isSuitable(room, request) && isFree(room, request)) {
                candidates.add(room);
            }
        }
        candidates.sort(Comparator.comparingInt(Room::capacity));
        if (candidates.isEmpty()) throw new IllegalStateException("No suitable room available");

        Booking booking = new Booking(nextId++, candidates.get(0), request);
        bookings.add(booking);
        System.out.println("[notification] Confirmed " + booking.id()
            + " for " + request.organizer());
        return booking;
    }

    public boolean cancel(long bookingId) {
        for (int i = 0; i < bookings.size(); i++) {
            if (bookings.get(i).id() == bookingId) {
                Booking removed = bookings.remove(i);
                System.out.println("[notification] Cancelled " + removed.id());
                return true;
            }
        }
        return false;
    }

    public List<Booking> allBookings() {
        return List.copyOf(bookings);
    }

    private boolean isFree(Room room, BookingRequest request) {
        if (schedule.isBusy(room.id(), request.date(), request.start(), request.end())) {
            return false;
        }
        for (Booking current : bookings) {
            if (current.room().id().equals(room.id())
                    && current.request().date().equals(request.date())
                    && overlap(request.start(), request.end(),
                               current.request().start(), current.request().end())) {
                return false;
            }
        }
        return true;
    }

    private boolean overlap(LocalTime firstStart, LocalTime firstEnd,
                            LocalTime secondStart, LocalTime secondEnd) {
        return firstStart.isBefore(secondEnd) && secondStart.isBefore(firstEnd);
    }
}