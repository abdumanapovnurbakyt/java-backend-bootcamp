INSERT INTO users (name, email) VALUES
    ('Aida', 'aida@example.com'), ('Bolat', 'bolat@example.com'),
    ('Dana', 'dana@example.com'), ('Yerlan', 'yerlan@example.com');

INSERT INTO rooms (name, capacity, floor) VALUES
    ('Alpha', 8, 1), ('Beta', 4, 1), ('Gamma', 12, 2), ('Delta', 6, NULL);

INSERT INTO bookings (room_id, user_id, start_time, end_time, status) VALUES
    (1, 1, '2026-03-02 10:00', '2026-03-02 12:00', 'PENDING'),
    (1, 2, '2026-03-02 13:00', '2026-03-02 13:30', 'CONFIRMED'),
    (1, 1, '2026-03-02 14:00', '2026-03-02 15:00', 'CONFIRMED'),
    (1, 3, '2026-03-02 16:00', '2026-03-02 19:00', 'CANCELLED'),
    (2, 2, '2026-03-02 10:00', '2026-03-02 11:30', 'CONFIRMED'),
    (2, 1, '2026-03-03 09:00', '2026-03-03 10:00', 'CONFIRMED'),
    (3, 3, '2026-03-02 09:30', '2026-03-02 10:00', 'CANCELLED'),
    (3, 1, '2026-03-03 11:00', '2026-03-03 14:00', 'CONFIRMED');