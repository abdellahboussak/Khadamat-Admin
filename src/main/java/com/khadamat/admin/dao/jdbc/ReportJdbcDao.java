/*
 * Projet : KHADAMAT
 * Fichier : ReportJdbcDao.java
 * Description : Implementation JDBC de ReportDao
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.dao.jdbc;

import com.khadamat.admin.dao.ReportDao;
import com.khadamat.admin.db.Database;
import com.khadamat.admin.model.ReportKind;
import com.khadamat.admin.model.ReportStatus;
import com.khadamat.admin.model.ReportView;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class ReportJdbcDao implements ReportDao {

    private static final String SELECT = "SELECT r.id, r.kind, r.reason, r.details, r.status, r.admin_note, "
            + "r.booking_id, CONCAT(ru.first_name, ' ', ru.last_name) AS reporter_name, "
            + "CONCAT(du.first_name, ' ', du.last_name) AS reported_name, r.created_at, r.closed_at "
            + "FROM reports r JOIN users ru ON ru.id = r.reporter_id "
            + "LEFT JOIN users du ON du.id = r.reported_user_id ";

    private final Database db;

    public ReportJdbcDao(Database db) {
        this.db = db;
    }

    @Override
    public List<ReportView> search(ReportStatus status) {
        String name = status == null ? null : status.name();
        return db.query(SELECT + "WHERE (? IS NULL OR r.status = ?) ORDER BY r.created_at DESC, r.id DESC LIMIT 500",
                ps -> {
                    ps.setString(1, name);
                    ps.setString(2, name);
                }, ReportJdbcDao::map);
    }

    @Override
    public Optional<ReportView> findById(long reportId) {
        return db.queryOne(SELECT + "WHERE r.id = ?", ps -> ps.setLong(1, reportId), ReportJdbcDao::map);
    }

    @Override
    public int review(long reportId, ReportStatus status, String adminNote, LocalDateTime closedAt) {
        return db.update("UPDATE reports SET status = ?, admin_note = ?, closed_at = ? WHERE id = ?", ps -> {
            ps.setString(1, status.name());
            ps.setString(2, adminNote);
            Binders.dateTime(ps, 3, closedAt);
            ps.setLong(4, reportId);
        });
    }

    private static ReportView map(ResultSet rs) throws SQLException {
        long booking = rs.getLong("booking_id");
        Long bookingId = rs.wasNull() ? null : booking;
        String reported = rs.getString("reported_name");
        return new ReportView(rs.getLong("id"), ReportKind.valueOf(rs.getString("kind")), rs.getString("reason"),
                rs.getString("details"), ReportStatus.valueOf(rs.getString("status")), rs.getString("admin_note"),
                bookingId, rs.getString("reporter_name"), reported == null ? "" : reported,
                rs.getObject("created_at", LocalDateTime.class), rs.getObject("closed_at", LocalDateTime.class));
    }
}
