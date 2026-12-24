package org.example.week1.day3;

public class BookingParseException extends RuntimeException{
    private final int lineNumber;

    public BookingParseException(int lineNumber, String message) {
        super(message);
        this.lineNumber = lineNumber;
    }

    public BookingParseException(int lineNumber, String message, Throwable cause) {
        super(message, cause);
        this.lineNumber = lineNumber;
    }

    public int getLineNumber() {
        return lineNumber;
    }
}
