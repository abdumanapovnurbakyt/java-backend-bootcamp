-- 1
SELECT DISTINCT user_id
FROM bookings
WHERE room_id = 1
ORDER BY user_id;

-- 2
SELECT name
FROM rooms
WHERE capacity BETWEEN 6 AND 10
ORDER BY name;

-- 3
SELECT name, COALESCE(floor, 0) AS floor
FROM rooms
ORDER BY name;

-- 4
SELECT name
FROM rooms
WHERE floor IS DISTINCT FROM 1
ORDER BY name;

-- 5
SELECT name
FROM users
WHERE name LIKE 'A%' OR name LIKE 'D%'
ORDER BY name;

-- 6
SELECT id
FROM bookings
WHERE status IN ('PENDING', 'CONFIRMED')
  AND start_time >= '2026-03-02 00:00:00'
  AND start_time < '2026-03-03 00:00:00'
ORDER BY start_time, id;

-- 7
SELECT id, end_time - start_time AS duration
FROM bookings
WHERE status <> 'CANCELLED'
ORDER BY duration DESC, id
LIMIT 3;

-- 8
SELECT COUNT(*) AS active_bookings
FROM bookings
WHERE status <> 'CANCELLED';

-- 9
SELECT
    COUNT(*) AS total_rooms,
    COUNT(floor) AS rooms_with_floor
FROM rooms;

-- 10
SELECT
    MIN(start_time) AS earliest_start,
    MAX(end_time) AS latest_end
FROM bookings;

-- 11
SELECT
    SUM(capacity) AS total_capacity,
    AVG(capacity) AS avg_capacity
FROM rooms
WHERE floor = 1;

-- 12
SELECT status, COUNT(*) AS booking_count
FROM bookings
GROUP BY status
ORDER BY booking_count DESC, status;

-- 13
SELECT
    room_id,
    COUNT(*) AS booking_count,
    SUM(end_time - start_time) AS total_duration
FROM bookings
WHERE status <> 'CANCELLED'
GROUP BY room_id
ORDER BY room_id;

-- 14
SELECT user_id, COUNT(*) AS booking_count
FROM bookings
WHERE status <> 'CANCELLED'
GROUP BY user_id
HAVING COUNT(*) >= 2
ORDER BY user_id;

-- 15
SELECT room_id, SUM(end_time - start_time) AS confirmed_duration
FROM bookings
WHERE status = 'CONFIRMED'
GROUP BY room_id
HAVING SUM(end_time - start_time) > INTERVAL '2 hours'
ORDER BY room_id;