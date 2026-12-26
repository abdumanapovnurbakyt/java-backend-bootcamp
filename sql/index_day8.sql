-- 1. Генерируем 200 000 броней, разбросанных по году (приём из темы 8: generate_series)
INSERT INTO bookings (room_id, user_id, start_time, end_time, status)
SELECT
    1 + (g % 4) AS room_id,
    1 + ((g * 7) % 4) AS user_id,
    ts AS start_time,
    ts + ((1 + (g % 4)) * INTERVAL '30 minutes') AS end_time,
    CASE (g % 10)
        WHEN 0 THEN 'CANCELLED'
        WHEN 1 THEN 'PENDING'
        ELSE 'CONFIRMED'
    END AS status
FROM (
    SELECT
        g,
        TIMESTAMP '2026-01-01 08:00:00'
            + (random() * INTERVAL '364 days')
            + ((g % 24) * INTERVAL '15 minutes') AS ts
    FROM generate_series(1, 200000) AS g
) AS s;

-- 2. Обновляем статистику планировщика
ANALYZE bookings;

-- 3. Замер ДО создания индекса: брони комнаты 1 за один день
EXPLAIN (ANALYZE, BUFFERS)
SELECT id, user_id, start_time, end_time, status
FROM bookings
WHERE room_id = 1
  AND start_time >= TIMESTAMP '2026-03-02 00:00:00'
  AND start_time <  TIMESTAMP '2026-03-03 00:00:00'
ORDER BY start_time, id;

-- 4. Создаём составной индекс (room_id, start_time)
CREATE INDEX idx_bookings_room_start_time
ON bookings (room_id, start_time);

-- 5. Повторный замер ПОСЛЕ создания индекса
EXPLAIN (ANALYZE, BUFFERS)
SELECT id, user_id, start_time, end_time, status
FROM bookings
WHERE room_id = 1
  AND start_time >= TIMESTAMP '2026-03-02 00:00:00'
  AND start_time <  TIMESTAMP '2026-03-03 00:00:00'
ORDER BY start_time, id;

/*
План ДО создания индекса:
 Gather Merge  (cost=5102.48..5111.80 rows=81 width=41) (actual time=6.881..8.724 rows=139 loops=1)
   Workers Planned: 1
   Workers Launched: 1
   Buffers: shared hit=2085
   ->  Sort  (cost=4102.47..4102.68 rows=81 width=41) (actual time=4.854..4.857 rows=70 loops=2)
         Sort Key: start_time, id
         Sort Method: quicksort  Memory: 31kB
         Buffers: shared hit=2085
         Worker 0:  Sort Method: quicksort  Memory: 27kB
         ->  Parallel Seq Scan on bookings  (cost=0.00..4099.91 rows=81 width=41) (actual time=0.014..4.774 rows=70 loops=2)
               Filter: ((start_time >= '2026-03-02 00:00:00'::timestamp without time zone) AND (start_time < '2026-03-03 00:00:00'::timestamp without time zone) AND (room_id = 1))
               Rows Removed by Filter: 99934
               Buffers: shared hit=2041
 Planning:
   Buffers: shared hit=44
 Planning Time: 0.121 ms
 Execution Time: 8.750 ms
*/

/*
План ПОСЛЕ создания индекса:
 Sort  (cost=443.57..443.92 rows=137 width=41) (actual time=0.255..0.260 rows=139 loops=1)
   Sort Key: start_time, id
   Sort Method: quicksort  Memory: 33kB
   Buffers: shared hit=138 read=4
   ->  Bitmap Heap Scan on bookings  (cost=6.17..438.71 rows=137 width=41) (actual time=0.115..0.229 rows=139 loops=1)
         Recheck Cond: ((room_id = 1) AND (start_time >= '2026-03-02 00:00:00'::timestamp without time zone) AND (start_time < '2026-03-03 00:00:00'::timestamp without time zone))
         Heap Blocks: exact=135
         Buffers: shared hit=138 read=4
         ->  Bitmap Index Scan on idx_bookings_room_start_time  (cost=0.00..6.13 rows=137 width=0) (actual time=0.097..0.097 rows=139 loops=1)
               Index Cond: ((room_id = 1) AND (start_time >= '2026-03-02 00:00:00'::timestamp without time zone) AND (start_time < '2026-03-03 00:00:00'::timestamp without time zone))
               Buffers: shared hit=3 read=4
 Planning:
   Buffers: shared hit=42 read=1
 Planning Time: 0.183 ms
 Execution Time: 0.297 ms
*/