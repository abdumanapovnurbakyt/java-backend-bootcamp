package org.example.week1.day2;

import org.example.week1.day1.Booking;
import org.example.week1.day1.Room;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;
import java.util.function.Function;

public class BookingStore {

    private final Map<Long, Booking> byId = new HashMap<>();

    public static final Comparator<Booking> BY_TIME =
            Comparator.comparing(Booking::start)
                    .thenComparing(Booking::end)
                    .thenComparingLong(Booking::id);

    public static final Comparator<Room> BY_ROOM =
            Comparator.comparing(Room::name)
                    .thenComparingLong(Room::id)
                    .thenComparingInt(Room::capacity);

    public static <K, V> Map<K, List<V>> groupBy(
            Collection<V> items,
            Function<V, K> keyFn
    ) {
        Objects.requireNonNull(items, "items");
        Objects.requireNonNull(keyFn, "keyFn");

        Map<K, List<V>> result = new LinkedHashMap<>();

        for (V item : items) {
            result.computeIfAbsent(
                    keyFn.apply(item),
                    key -> new ArrayList<>()
            ).add(item);
        }

        return result;
    }

    public void add(Booking booking) {
        Objects.requireNonNull(booking, "booking");

        if (byId.putIfAbsent(booking.id(), booking) != null) {
            throw new IllegalArgumentException(
                    "Бронь с id " + booking.id() + " уже существует"
            );
        }
    }

    public void update(Booking booking) {
        Objects.requireNonNull(booking, "booking");

        if (byId.replace(booking.id(), booking) == null) {
            throw new NoSuchElementException(
                    "Бронь с id " + booking.id() + " не найдена"
            );
        }
    }

    public Booking get(long id) {
        return find(id).orElseThrow(
                () -> new NoSuchElementException(
                        "Booking " + id + " not found"
                )
        );
    }

    public List<Booking> all() {
        List<Booking> bookings = new ArrayList<>(byId.values());

        bookings.sort(BY_TIME);

        return List.copyOf(bookings);
    }

    public Optional<Booking> find(long id) {
        return Optional.ofNullable(byId.get(id));
    }

    public List<Booking> forRoom(long roomId) {
        List<Booking> bookings = new ArrayList<>();

        for (Booking booking : byId.values()) {
            if (booking.room().id() == roomId) {
                bookings.add(booking);
            }
        }

        bookings.sort(BY_TIME);

        return List.copyOf(bookings);
    }

    public List<Booking> activeForRoom(long roomId) {
        List<Booking> bookings = new ArrayList<>();

        for (Booking booking : forRoom(roomId)) {
            if (booking.isActive()) {
                bookings.add(booking);
            }
        }

        return List.copyOf(bookings);
    }

    public Map<Room, List<Booking>> byRoom() {
        List<Booking> sortedBookings = all();

        Map<Room, List<Booking>> groupedBookings =
                groupBy(sortedBookings, Booking::room);

        Map<Room, List<Booking>> result =
                new TreeMap<>(BY_ROOM);

        for (Map.Entry<Room, List<Booking>> entry
                : groupedBookings.entrySet()) {

            result.put(
                    entry.getKey(),
                    List.copyOf(entry.getValue())
            );
        }

        return Collections.unmodifiableMap(result);
    }
}