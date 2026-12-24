package org.example.week1.day1;

import java.util.Objects;

public record Room(
        long id,
        String name,
        int capacity
) {

    public Room {
        Objects.requireNonNull(name, "name");

        name = name.strip();

        if (name.isEmpty()) {
            throw new IllegalArgumentException(
                    "Room name must not be blank"
            );
        }

        if (capacity <= 0) {
            throw new IllegalArgumentException(
                    "Room capacity must be greater than zero"
            );
        }
    }
}