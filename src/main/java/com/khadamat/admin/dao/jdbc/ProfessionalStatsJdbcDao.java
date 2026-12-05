/*
 * Projet : KHADAMAT
 * Fichier : ProfessionalStatsJdbcDao.java
 * Description : Implementation JDBC de ProfessionalStatsDao (une requete avec sous-requetes d'agregation)
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.dao.jdbc;

import com.khadamat.admin.dao.ProfessionalStatsDao;
import com.khadamat.admin.db.Database;
import com.khadamat.admin.model.ProfessionalStats;
import com.khadamat.admin.model.UserStatus;
import com.khadamat.admin.model.VerificationStatus;

import java.util.List;

public class ProfessionalStatsJdbcDao implements ProfessionalStatsDao {

    private final Database db;

    public ProfessionalStatsJdbcDao(Database db) {
        this.db = db;
    }

    @Override
    public List<ProfessionalStats> findAll() {
        return db.query("SELECT p.user_id, CONCAT(u.first_name, ' ', u.last_name) AS full_name, p.business_name, "
                + "p.city, p.verification_status, u.status AS account_status, p.rating_avg, p.rating_count, "
                + "p.completed_count, u.failed_login_attempts, "
                + "(SELECT COUNT(*) FROM bookings b WHERE b.professional_id = p.user_id) AS total_bookings, "
                + "(SELECT COUNT(*) FROM bookings b WHERE b.professional_id = p.user_id AND b.status = 'CANCELLED' "
                + "AND b.cancelled_by = 'PROFESSIONAL') AS cancelled_by_pro, "
                + "(SELECT COUNT(*) FROM reports r WHERE r.reported_user_id = p.user_id AND r.status <> 'CLOSED') "
                + "AS open_reports FROM professionals p JOIN users u ON u.id = p.user_id ORDER BY p.user_id",
                Database.NO_PARAMS, rs -> new ProfessionalStats(rs.getLong("user_id"), rs.getString("full_name"),
                        rs.getString("business_name"), rs.getString("city"),
                        VerificationStatus.valueOf(rs.getString("verification_status")),
                        UserStatus.valueOf(rs.getString("account_status")),
                        rs.getBigDecimal("rating_avg").doubleValue(), rs.getInt("rating_count"),
                        rs.getInt("completed_count"), rs.getInt("total_bookings"), rs.getInt("cancelled_by_pro"),
                        rs.getInt("open_reports"), rs.getInt("failed_login_attempts")));
    }
}
