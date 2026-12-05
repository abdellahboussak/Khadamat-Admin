/*
 * Projet : KHADAMAT
 * Fichier : StatsJdbcDao.java
 * Description : Implementation JDBC de StatsDao
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.dao.jdbc;

import com.khadamat.admin.dao.StatsDao;
import com.khadamat.admin.db.Database;
import com.khadamat.admin.model.DashboardCounters;
import com.khadamat.admin.model.DayCount;
import com.khadamat.admin.model.LabelCount;
import com.khadamat.admin.model.TopProfessional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class StatsJdbcDao implements StatsDao {

    private final Database db;

    public StatsJdbcDao(Database db) {
        this.db = db;
    }

    @Override
    public DashboardCounters counters(LocalDateTime todayStart, LocalDateTime tomorrowStart, LocalDateTime revenueFrom) {
        return db.queryOne("SELECT "
                + "(SELECT COUNT(*) FROM users WHERE status = 'ACTIVE') AS active_users, "
                + "(SELECT COUNT(*) FROM professionals WHERE verification_status = 'VERIFIED') AS verified, "
                + "(SELECT COUNT(*) FROM professionals WHERE verification_status = 'PENDING') AS pending, "
                + "(SELECT COUNT(*) FROM reports WHERE status <> 'CLOSED') AS open_reports, "
                + "(SELECT COUNT(*) FROM bookings WHERE scheduled_start >= ? AND scheduled_start < ?) AS today, "
                + "(SELECT COALESCE(SUM(final_price), 0) FROM bookings WHERE status = 'COMPLETED' "
                + "AND scheduled_start >= ? AND scheduled_start < ?) AS revenue", ps -> {
            ps.setObject(1, todayStart);
            ps.setObject(2, tomorrowStart);
            ps.setObject(3, revenueFrom);
            ps.setObject(4, tomorrowStart);
        }, rs -> new DashboardCounters(rs.getInt("active_users"), rs.getInt("verified"), rs.getInt("pending"),
                rs.getInt("open_reports"), rs.getInt("today"), rs.getBigDecimal("revenue")))
                .orElse(new DashboardCounters(0, 0, 0, 0, 0, BigDecimal.ZERO));
    }

    @Override
    public List<DayCount> bookingsPerDay(LocalDateTime from, LocalDateTime toExclusive) {
        return db.query("SELECT DATE(scheduled_start) AS d, COUNT(*) AS n FROM bookings "
                + "WHERE scheduled_start >= ? AND scheduled_start < ? GROUP BY DATE(scheduled_start) ORDER BY d", ps -> {
            ps.setObject(1, from);
            ps.setObject(2, toExclusive);
        }, rs -> new DayCount(rs.getObject("d", LocalDate.class), rs.getInt("n")));
    }

    @Override
    public List<LabelCount> bookingsByStatus() {
        return db.query("SELECT status, COUNT(*) AS n FROM bookings GROUP BY status", Database.NO_PARAMS,
                rs -> new LabelCount(rs.getString("status"), rs.getInt("n")));
    }

    @Override
    public List<LabelCount> bookingsByCategory() {
        return db.query("SELECT c.name_fr, COUNT(*) AS n FROM bookings b JOIN services s ON s.id = b.service_id "
                + "JOIN categories c ON c.id = s.category_id GROUP BY c.id, c.name_fr ORDER BY n DESC, c.name_fr",
                Database.NO_PARAMS, rs -> new LabelCount(rs.getString("name_fr"), rs.getInt("n")));
    }

    @Override
    public List<TopProfessional> topProfessionals(int limit) {
        return db.query("SELECT business_name, rating_avg, completed_count FROM professionals "
                + "WHERE verification_status = 'VERIFIED' ORDER BY completed_count DESC, rating_avg DESC, user_id "
                + "LIMIT ?", ps -> ps.setInt(1, limit),
                rs -> new TopProfessional(rs.getString("business_name"), rs.getBigDecimal("rating_avg").doubleValue(),
                        rs.getInt("completed_count")));
    }
}
