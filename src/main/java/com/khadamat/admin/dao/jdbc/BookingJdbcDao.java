/*
 * Projet : KHADAMAT
 * Fichier : BookingJdbcDao.java
 * Description : Implementation JDBC de BookingDao (lecture seule)
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.dao.jdbc;

import com.khadamat.admin.dao.BookingDao;
import com.khadamat.admin.db.Database;
import com.khadamat.admin.model.BookingStatus;
import com.khadamat.admin.model.BookingView;
import com.khadamat.admin.model.StatusChange;
import com.khadamat.admin.util.SqlText;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class BookingJdbcDao implements BookingDao {

    private static final String SELECT = "SELECT b.id, CONCAT(cu.first_name, ' ', cu.last_name) AS client_name, "
            + "p.business_name, s.title, b.scheduled_start, b.scheduled_end, b.status, b.estimated_price, "
            + "b.final_price, b.cancel_reason, b.cancelled_by, b.created_at FROM bookings b "
            + "JOIN users cu ON cu.id = b.client_id JOIN professionals p ON p.user_id = b.professional_id "
            + "JOIN services s ON s.id = b.service_id ";

    private final Database db;

    public BookingJdbcDao(Database db) {
        this.db = db;
    }

    @Override
    public List<BookingView> search(BookingStatus status, LocalDate from, LocalDate to, String text) {
        String statusName = status == null ? null : status.name();
        LocalDateTime start = from == null ? null : from.atStartOfDay();
        LocalDateTime endExclusive = to == null ? null : to.plusDays(1).atStartOfDay();
        String pattern = SqlText.likeContains(text);
        return db.query(SELECT + "WHERE (? IS NULL OR b.status = ?) AND (? IS NULL OR b.scheduled_start >= ?) "
                + "AND (? IS NULL OR b.scheduled_start < ?) AND (? = '' OR CONCAT(cu.first_name, ' ', cu.last_name) "
                + "LIKE ? OR p.business_name LIKE ? OR s.title LIKE ?) ORDER BY b.scheduled_start DESC LIMIT 500",
                ps -> {
                    ps.setString(1, statusName);
                    ps.setString(2, statusName);
                    Binders.dateTime(ps, 3, start);
                    Binders.dateTime(ps, 4, start);
                    Binders.dateTime(ps, 5, endExclusive);
                    Binders.dateTime(ps, 6, endExclusive);
                    ps.setString(7, text);
                    ps.setString(8, pattern);
                    ps.setString(9, pattern);
                    ps.setString(10, pattern);
                }, BookingJdbcDao::map);
    }

    @Override
    public Optional<BookingView> findById(long bookingId) {
        return db.queryOne(SELECT + "WHERE b.id = ?", ps -> ps.setLong(1, bookingId), BookingJdbcDao::map);
    }

    @Override
    public List<StatusChange> findHistory(long bookingId) {
        return db.query("SELECT h.from_status, h.to_status, CONCAT(u.first_name, ' ', u.last_name) AS changed_by, "
                + "h.note, h.changed_at FROM booking_status_history h LEFT JOIN users u ON u.id = h.changed_by "
                + "WHERE h.booking_id = ? ORDER BY h.changed_at, h.id", ps -> ps.setLong(1, bookingId),
                rs -> new StatusChange(rs.getString("from_status"), rs.getString("to_status"),
                        rs.getString("changed_by"), rs.getString("note"),
                        rs.getObject("changed_at", LocalDateTime.class)));
    }

    private static BookingView map(ResultSet rs) throws SQLException {
        return new BookingView(rs.getLong("id"), rs.getString("client_name"), rs.getString("business_name"),
                rs.getString("title"), rs.getObject("scheduled_start", LocalDateTime.class),
                rs.getObject("scheduled_end", LocalDateTime.class), BookingStatus.valueOf(rs.getString("status")),
                rs.getBigDecimal("estimated_price"), rs.getBigDecimal("final_price"), rs.getString("cancel_reason"),
                rs.getString("cancelled_by"), rs.getObject("created_at", LocalDateTime.class));
    }
}
