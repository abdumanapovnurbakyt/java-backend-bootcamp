package org.example.week1.day1;

import java.util.Locale;
import java.util.Objects;

public record User(
        long id,
        String name,
        String email
) {

    public User {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(email, "email");

        name = name.strip();
        email = email.strip().toLowerCase(Locale.ROOT);

        if (name.isEmpty()) {
            throw new IllegalArgumentException(
                    "User name must not be blank"
            );
        }

        if (email.isEmpty()) {
            throw new IllegalArgumentException(
                    "Email must not be blank"
            );
        }

        if (!email.contains("@")) {
            throw new IllegalArgumentException(
                    "Email must contain '@', got: " + email
            );
        }
    }
}