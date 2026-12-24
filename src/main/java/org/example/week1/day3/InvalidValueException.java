package org.example.week1.day3;

public class InvalidValueException extends BookingParseException {
    public InvalidValueException(int lineNumber, String message) {
        super(lineNumber, message);
    }

    public InvalidValueException(int lineNumber, String message, Throwable cause) {
        super(lineNumber, message, cause);
    }
}
