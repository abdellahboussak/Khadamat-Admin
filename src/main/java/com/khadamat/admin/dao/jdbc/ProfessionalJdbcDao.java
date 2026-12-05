/*
 * Projet : KHADAMAT
 * Fichier : ProfessionalJdbcDao.java
 * Description : Implementation JDBC de ProfessionalDao (verification des profils)
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.dao.jdbc;

import com.khadamat.admin.dao.ProfessionalDao;
import com.khadamat.admin.db.Database;
import com.khadamat.admin.model.PendingVerification;
import com.khadamat.admin.model.VerificationStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class ProfessionalJdbcDao implements ProfessionalDao {

    private final Database db;

    public ProfessionalJdbcDao(Database db) {
        this.db = db;
    }

    @Override
    public List<PendingVerification> findPending() {
        return db.query("SELECT p.user_id, u.first_name, u.last_name, p.business_name, p.city, u.phone, u.email, "
                + "p.cin_encrypted FROM professionals p JOIN users u ON u.id = p.user_id "
                + "WHERE p.verification_status = 'PENDING' ORDER BY p.user_id", Database.NO_PARAMS,
                rs -> new PendingVerification(rs.getLong("user_id"), rs.getString("first_name"),
                        rs.getString("last_name"), rs.getString("business_name"), rs.getString("city"),
                        rs.getString("phone"), rs.getString("email"), rs.getString("cin_encrypted")));
    }

    @Override
    public Optional<VerificationStatus> findVerificationStatus(long professionalId) {
        return db.queryOne("SELECT verification_status FROM professionals WHERE user_id = ?",
                ps -> ps.setLong(1, professionalId),
                rs -> VerificationStatus.valueOf(rs.getString("verification_status")));
    }

    @Override
    public int markVerified(long professionalId, LocalDateTime verifiedAt) {
        return db.update("UPDATE professionals SET verification_status = 'VERIFIED', verified_at = ?, "
                + "verification_note = NULL WHERE user_id = ? AND verification_status = 'PENDING'", ps -> {
            ps.setObject(1, verifiedAt);
            ps.setLong(2, professionalId);
        });
    }

    @Override
    public int markRejected(long professionalId, String note) {
        return db.update("UPDATE professionals SET verification_status = 'REJECTED', verification_note = ? "
                + "WHERE user_id = ? AND verification_status = 'PENDING'", ps -> {
            ps.setString(1, note);
            ps.setLong(2, professionalId);
        });
    }
}
