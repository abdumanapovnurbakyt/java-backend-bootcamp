package org.example.week1.day3;

import java.util.Objects;

public record ParseError(int lineNumber, String line, String message) {
    public ParseError {
        if (lineNumber <= 0) {
            throw new IllegalArgumentException("Номер строки должен быть больше нуля: " + lineNumber);
        }
        Objects.requireNonNull(message, "message не может быть null");
    }
}
