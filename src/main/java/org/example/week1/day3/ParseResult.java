package org.example.week1.day3;

import org.example.week1.day1.Booking;

import java.util.List;

public record ParseResult(List<Booking> bookings, List<ParseError> errors) {
    public ParseResult{
        bookings = List.copyOf(bookings);
        errors = List.copyOf(errors);
    }
}
