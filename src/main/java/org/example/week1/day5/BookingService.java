package org.example.week1.day5;

import org.example.week1.day1.Booking;
import org.example.week1.day1.Room;
import org.example.week1.day1.User;

import java.time.LocalDateTime;

public interface BookingService {

    Booking book(Room room, User user, LocalDateTime start, LocalDateTime end);

    long countActive(long roomId);
}