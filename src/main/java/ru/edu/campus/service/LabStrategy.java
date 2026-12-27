package ru.edu.campus.service;

import ru.edu.campus.model.BookingRequest;
import ru.edu.campus.model.Room;
import ru.edu.campus.model.RoomType;

public final class LabStrategy implements RoomSelectionStrategy {
    @Override
    public boolean isSuitable(Room room, BookingRequest request) {
        return room.type() == RoomType.COMPUTER_LAB
            && room.capacity() >= request.attendees();
    }
}