package org.example.week1.day3;

public class InvalidFormatException extends BookingParseException {
    public InvalidFormatException(int lineNumber, String message) {
        super(lineNumber, message);
    }
}
