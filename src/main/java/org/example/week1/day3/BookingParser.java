
package org.example.week1.day3;

import org.example.week1.day1.Booking;
import org.example.week1.day1.Room;
import org.example.week1.day1.User;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.*;

public class BookingParser {

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("dd.MM.uuuu HH:mm")
                    .withResolverStyle(ResolverStyle.STRICT);

    public ParseResult parse(Path path) {
        Objects.requireNonNull(path, "path");

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            return parseLines(reader);
        } catch (IOException e) {
            throw new BookingFileException("Ошибка чтения CSV-файла: " + path, e);
        }
    }

    public ParseResult parse(BufferedReader reader) {
        Objects.requireNonNull(reader, "reader");

        try {
            return parseLines(reader);
        } catch (IOException e) {
            throw new BookingFileException("Ошибка чтения CSV-файла", e);
        }
    }

    private ParseResult parseLines(BufferedReader reader) throws IOException {
        Session session = new Session(LocalDateTime.now());
        List<Booking> bookings = new ArrayList<>();
        List<ParseError> errors = new ArrayList<>();

        String line;
        int lineNumber = 0;

        while ((line = reader.readLine()) != null) {
            lineNumber++;

            if (lineNumber == 1 && line.startsWith("id,")) {
                continue;
            }

            if (line.isBlank()) {
                continue;
            }

            try {
                bookings.add(session.parseLine(line, lineNumber));
            } catch (BookingParseException e) {
                errors.add(new ParseError(e.getLineNumber(), line, e.getMessage()));
            }
        }

        return new ParseResult(bookings, errors);
    }

    private static class Session {

        private final Set<Long> bookingIds = new HashSet<>();
        private final Map<Long, Room> rooms = new HashMap<>();
        private final Map<Long, User> users = new HashMap<>();
        private final LocalDateTime now;

        private Session(LocalDateTime now) {
            this.now = Objects.requireNonNull(now, "now");
        }

        private Booking parseLine(String line, int lineNumber) {

            String[] fields = splitLine(line);

            if (fields.length != 9) {
                throw new InvalidFormatException(
                        lineNumber,
                        "Ожидали 9 полей, получили " + fields.length
                );
            }

            long id = parseLong(fields[0], "id", lineNumber);
            long roomId = parseLong(fields[1], "roomId", lineNumber);
            String roomName = fields[2].trim();
            int capacity = parseInt(fields[3], "capacity", lineNumber);
            long userId = parseLong(fields[4], "userId", lineNumber);
            String userName = fields[5].trim();
            String email = fields[6].trim();

            LocalDateTime start = parseBookingTime(fields[7], lineNumber);
            LocalDateTime end = parseBookingTime(fields[8], lineNumber);

            Room room;

            try {
                room = new Room(roomId, roomName, capacity);
            } catch (IllegalArgumentException e) {
                throw new InvalidValueException(
                        lineNumber,
                        "Ошибка room: " + e.getMessage(),
                        e
                );
            }

            User user;

            try {
                user = new User(userId, userName, email);
            } catch (IllegalArgumentException e) {
                throw new InvalidValueException(
                        lineNumber,
                        "Ошибка user: " + e.getMessage(),
                        e
                );
            }

            Booking booking;

            try {
                booking = Booking.request(
                        id,
                        room,
                        user,
                        start,
                        end,
                        now
                );
            } catch (IllegalArgumentException e) {
                throw new InvalidValueException(
                        lineNumber,
                        "Ошибка booking: " + e.getMessage(),
                        e
                );
            }


            if (bookingIds.contains(id)) {
                throw new InvalidValueException(
                        lineNumber,
                        "Бронь с id " + id + " уже существует"
                );
            }

            Room existingRoom = rooms.get(roomId);

            if (existingRoom != null && !existingRoom.equals(room)) {
                throw new InvalidValueException(
                        lineNumber,
                        "Комната с id " + roomId
                                + " имеет разные данные"
                );
            }

            User existingUser = users.get(userId);

            if (existingUser != null && !existingUser.equals(user)) {
                throw new InvalidValueException(
                        lineNumber,
                        "Пользователь с id " + userId
                                + " имеет разные данные"
                );
            }


            bookingIds.add(id);
            rooms.putIfAbsent(roomId, room);
            users.putIfAbsent(userId, user);

            return booking;
        }

        private String[] splitLine(String line) {
            return line.split(",", -1);
        }

        private long parseLong(
                String value,
                String fieldName,
                int lineNumber
        ) {
            try {
                return Long.parseLong(value.trim());
            } catch (NumberFormatException e) {
                throw new InvalidValueException(
                        lineNumber,
                        "Неверное значение поля " + fieldName
                                + ": " + value,
                        e
                );
            }
        }

        private int parseInt(
                String value,
                String fieldName,
                int lineNumber
        ) {
            try {
                return Integer.parseInt(value.trim());
            } catch (NumberFormatException e) {
                throw new InvalidValueException(
                        lineNumber,
                        "Неверное значение поля " + fieldName
                                + ": " + value,
                        e
                );
            }
        }

        private LocalDateTime parseBookingTime(
                String value,
                int lineNumber
        ) {
            try {
                return LocalDateTime.parse(
                        value.trim(),
                        FORMATTER
                );
            } catch (DateTimeParseException e) {
                throw new InvalidValueException(
                        lineNumber,
                        "Неверный формат даты: " + value,
                        e
                );
            }
        }
    }
}
