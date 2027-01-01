package org.example.week2.day9;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcBookingRepository {

    private static final String FIND_BY_ROOM_SQL = """
            SELECT b.id,
                   r.name AS room_name,
                   u.name AS user_name,
                   b.start_time,
                   b.end_time,
                   b.status
            FROM bookings b
            JOIN rooms r ON r.id = b.room_id
            JOIN users u ON u.id = b.user_id
            WHERE r.name = ?
            ORDER BY b.start_time ASC, b.id ASC
            """;

    private static final String CANCEL_SQL = """
            UPDATE bookings
            SET status = 'CANCELLED'
            WHERE id = ?
              AND status <> 'CANCELLED'
            """;

    private static final String SELECT_FOR_RESCHEDULE_SQL = """
            SELECT room_id, user_id, status
            FROM bookings
            WHERE id = ?
            """;

    private static final String MARK_CANCELLED_SQL = """
            UPDATE bookings
            SET status = 'CANCELLED'
            WHERE id = ?
              AND status <> 'CANCELLED'
            RETURNING id
            """;

    private static final String INSERT_RESCHEDULED_SQL = """
            INSERT INTO bookings (room_id, user_id, start_time, end_time, status)
            VALUES (?, ?, ?, ?, 'PENDING')
            RETURNING id
            """;

    private final DataSource dataSource;

    public JdbcBookingRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public List<ScheduleRow> findByRoom(String roomName) {
        List<ScheduleRow> rows = new ArrayList<>();
        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(FIND_BY_ROOM_SQL)) {

            ps.setString(1, roomName);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new ScheduleRow(
                            rs.getLong("id"),
                            rs.getString("room_name"),
                            rs.getString("user_name"),
                            rs.getObject("start_time", LocalDateTime.class),
                            rs.getObject("end_time", LocalDateTime.class),
                            rs.getString("status")
                    ));
                }
            }
            return rows;
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to load schedule for room: " + roomName, e);
        }
    }

    public boolean cancel(long id) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(CANCEL_SQL)) {

            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to cancel booking id=" + id, e);
        }
    }

    public long reschedule(long id, LocalDateTime start, LocalDateTime end) {
        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);

            try {
                long roomId;
                long userId;

                try (PreparedStatement ps = connection.prepareStatement(SELECT_FOR_RESCHEDULE_SQL)) {
                    ps.setLong(1, id);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new IllegalStateException("Booking not found: id=" + id);
                        }
                        String status = rs.getString("status");
                        if ("CANCELLED".equals(status)) {
                            throw new IllegalStateException("Booking is already cancelled: id=" + id);
                        }
                        roomId = rs.getLong("room_id");
                        userId = rs.getLong("user_id");
                    }
                }

                try (PreparedStatement ps = connection.prepareStatement(MARK_CANCELLED_SQL)) {
                    ps.setLong(1, id);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new IllegalStateException("Failed to cancel booking: id=" + id);
                        }
                    }
                }

                long newId;
                try (PreparedStatement ps = connection.prepareStatement(INSERT_RESCHEDULED_SQL)) {
                    ps.setLong(1, roomId);
                    ps.setLong(2, userId);
                    ps.setObject(3, start);
                    ps.setObject(4, end);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new IllegalStateException("Database did not return new booking id for id=" + id);
                        }
                        newId = rs.getLong("id");
                    }
                }

                connection.commit();
                return newId;
            } catch (RuntimeException | SQLException e) {
                rollbackQuietly(connection, e);
                if (e instanceof IllegalStateException ise) {
                    throw ise;
                }
                throw new IllegalStateException(
                        "Failed to reschedule booking id=" + id + " to " + start + " - " + end, e);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to open connection to reschedule booking id=" + id, e);
        }
    }

    private void rollbackQuietly(Connection connection, Exception cause) {
        try {
            connection.rollback();
        } catch (SQLException rollbackEx) {
            cause.addSuppressed(rollbackEx);
        }
    }
}