package org.example.week1.day3;

import org.example.week1.day1.Booking;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.StringReader;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BookingParserTest {

    private static final Path CSV = Path.of("src", "test", "resources", "bookings.csv");

    private final BookingParser parser = new BookingParser();

    @Test
    void badLinesDoNotStopParsing() {
        ParseResult result = parser.parse(CSV);

        assertEquals(List.of(1L, 2L, 3L), bookingIds(result));
        assertEquals(
                List.of(6, 7, 8, 9, 10, 11, 12),
                result.errors().stream().map(ParseError::lineNumber).toList()
        );
    }

    @Test
    void nonexistentDateIsAnError() {
        String line = "7,10,Alpha,8,1,Aida,aida@example.com,31.02.2026 14:00,31.02.2026 15:00";

        ParseResult result = parser.parse(new BufferedReader(new StringReader(line)));

        assertEquals(List.of(), result.bookings());
        assertEquals(1, result.errors().size());

        ParseError error = result.errors().get(0);
        assertEquals(1, error.lineNumber());
        assertEquals(line, error.line());
        assertTrue(error.message().contains("31.02.2026"));
    }

    @Test
    void parserKeepsNoStateBetweenCalls() {
        ParseResult first = parser.parse(CSV);
        ParseResult second = parser.parse(CSV);

        // Брони целиком не сравниваем: в статусе хранится время разбора
        assertEquals(bookingIds(first), bookingIds(second));
        assertEquals(first.errors(), second.errors());
    }

    @Test
    void missingFileThrowsWithCause() {
        Path missing = Path.of("no-such-file.csv");

        BookingFileException e = assertThrows(BookingFileException.class, () -> parser.parse(missing));

        assertInstanceOf(NoSuchFileException.class, e.getCause());
        assertTrue(e.getMessage().contains("no-such-file.csv"));
    }

    private static List<Long> bookingIds(ParseResult result) {
        return result.bookings().stream().map(Booking::id).toList();
    }
}
