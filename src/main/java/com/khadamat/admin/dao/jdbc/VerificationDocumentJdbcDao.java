/*
 * Projet : KHADAMAT
 * Fichier : VerificationDocumentJdbcDao.java
 * Description : Implementation JDBC de VerificationDocumentDao (table verification_documents du backend)
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.dao.jdbc;

import com.khadamat.admin.dao.VerificationDocumentDao;
import com.khadamat.admin.db.Database;
import com.khadamat.admin.model.VerificationDocuments;

import java.util.Optional;

public class VerificationDocumentJdbcDao implements VerificationDocumentDao {

    private final Database db;

    public VerificationDocumentJdbcDao(Database db) {
        this.db = db;
    }

    @Override
    public boolean isAvailable() {
        return db.queryOne("SELECT 1 AS present FROM information_schema.tables "
                + "WHERE table_schema = DATABASE() AND table_name = 'verification_documents'",
                Database.NO_PARAMS, rs -> rs.getInt("present")).isPresent();
    }

    @Override
    public Optional<VerificationDocuments> find(long professionalId) {
        return db.queryOne("SELECT card_name, card_image, selfie_image FROM verification_documents "
                + "WHERE professional_id = ?", ps -> ps.setLong(1, professionalId),
                rs -> new VerificationDocuments(rs.getString("card_name"), rs.getBytes("card_image"),
                        rs.getBytes("selfie_image")));
    }

    @Override
    public void delete(long professionalId) {
        db.update("DELETE FROM verification_documents WHERE professional_id = ?",
                ps -> ps.setLong(1, professionalId));
    }
}
