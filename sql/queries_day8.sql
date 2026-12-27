-- 1
SELECT
    b.id,
    r.name AS room_name,
    u.name AS user_name,
    b.start_time
FROM bookings b
JOIN rooms r ON r.id = b.room_id
JOIN users u ON u.id = b.user_id
ORDER BY b.id;

-- 2
SELECT r.name AS room_name
FROM bookings b
JOIN rooms r ON r.id = b.room_id
JOIN users u ON u.id = b.user_id
WHERE u.name = 'Aida'
  AND b.status = 'CONFIRMED'
ORDER BY b.start_time;

-- 3
SELECT b.id
FROM bookings b
JOIN rooms r ON r.id = b.room_id
WHERE r.floor = 1
ORDER BY b.id;

-- 4
SELECT
    r.name AS room_name,
    COUNT(b.id) AS bookings_count
FROM rooms r
LEFT JOIN bookings b ON b.room_id = r.id
GROUP BY r.id, r.name
ORDER BY r.name;

-- 5
SELECT r.name AS room_name
FROM rooms r
LEFT JOIN bookings b ON b.room_id = r.id
WHERE b.id IS NULL
ORDER BY r.name;

-- 6
SELECT u.name AS user_name
FROM users u
LEFT JOIN bookings b
    ON b.user_id = u.id
   AND b.status <> 'CANCELLED'
WHERE b.id IS NULL
ORDER BY u.name;

-- 7
SELECT
    u.name AS user_name,
    COUNT(b.id) AS active_bookings_count
FROM users u
LEFT JOIN bookings b
    ON b.user_id = u.id
   AND b.status <> 'CANCELLED'
GROUP BY u.id, u.name
ORDER BY active_bookings_count DESC, u.name;

-- 8
SELECT
    r.name AS room_name,
    COALESCE(SUM(b.end_time - b.start_time), INTERVAL '0') AS confirmed_duration
FROM rooms r
LEFT JOIN bookings b
    ON b.room_id = r.id
   AND b.status = 'CONFIRMED'
GROUP BY r.id, r.name
ORDER BY r.name;

-- 9
SELECT DISTINCT
    u.name AS user_name,
    r.name AS room_name
FROM bookings b
JOIN users u ON u.id = b.user_id
JOIN rooms r ON r.id = b.room_id
ORDER BY u.name, r.name;

-- 10
SELECT
    u.name AS user_name,
    COUNT(DISTINCT b.room_id) AS distinct_rooms_count
FROM users u
JOIN bookings b ON b.user_id = u.id
GROUP BY u.id, u.name
HAVING COUNT(DISTINCT b.room_id) > 1
ORDER BY distinct_rooms_count DESC, u.name;

-- 11
SELECT name AS room_name
FROM rooms
WHERE capacity > (
    SELECT AVG(capacity)
    FROM rooms
)
ORDER BY name;

-- 12
SELECT u.name AS user_name
FROM users u
WHERE u.id IN (
    SELECT b.user_id
    FROM bookings b
    JOIN rooms r ON r.id = b.room_id
    WHERE r.name = 'Beta'
)
ORDER BY u.name;

-- 13
SELECT u.name AS user_name
FROM users u
WHERE NOT EXISTS (
    SELECT 1
    FROM bookings b
    JOIN rooms r ON r.id = b.room_id
    WHERE b.user_id = u.id
      AND r.name = 'Gamma'
)
ORDER BY u.name;

-- 14
SELECT
    r.name AS room_name,
    u.name AS user_name
FROM bookings b
JOIN rooms r ON r.id = b.room_id
JOIN users u ON u.id = b.user_id
WHERE b.status <> 'CANCELLED'
  AND (b.end_time - b.start_time) = (
      SELECT MAX(end_time - start_time)
      FROM bookings
      WHERE status <> 'CANCELLED'
  )
ORDER BY b.id;

-- 15
SELECT
    b.id,
    r.name AS room_name
FROM bookings b
JOIN rooms r ON r.id = b.room_id
WHERE (b.end_time - b.start_time) > (
    SELECT AVG(end_time - start_time)
    FROM bookings
)
ORDER BY b.id;

/*
Нормализация (часть Г): что пойдёт не так, если добавить в bookings столбец room_name?
1. Аномалия обновления (рассинхрон): при переименовании комнаты в rooms.name
   старые записи в bookings.room_name сами не обновятся — room_id и room_name
   начнут противоречить друг другу.
2. Аномалия вставки/изменения: в бронь можно записать room_id одной комнаты и
   room_name другой (или несуществующей), если нет триггера/составного FK.
3. Лишний объём данных и индексов: дублирование названия комнаты в каждой
   строке bookings раздувает таблицу и кэш.
4. Нарушение 3НФ: room_name зависит от room_id, а не от ключа бронирования.
*/