/*
 * Projet : KHADAMAT
 * Fichier : AuditJdbcDao.java
 * Description : Implementation JDBC de AuditDao et AuditQueryDao (ecriture et lecture de admin_audit_log)
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.dao.jdbc;

import com.khadamat.admin.dao.AuditDao;
import com.khadamat.admin.dao.AuditQueryDao;
import com.khadamat.admin.db.Database;
import com.khadamat.admin.model.AuditEntry;
import com.khadamat.admin.model.AuditView;

import java.sql.Types;
import java.time.LocalDateTime;
import java.util.List;

public class AuditJdbcDao implements AuditDao, AuditQueryDao {

    private final Database db;

    public AuditJdbcDao(Database db) {
        this.db = db;
    }

    @Override
    public long insert(AuditEntry e) {
        return db.insert("INSERT INTO admin_audit_log (admin_id, action, target_type, target_id, details, created_at) "
                + "VALUES (?, ?, ?, ?, ?, ?)", ps -> {
            ps.setLong(1, e.adminId());
            ps.setString(2, e.action());
            ps.setString(3, e.targetType());
            if (e.targetId() == null) {
                ps.setNull(4, Types.BIGINT);
            } else {
                ps.setLong(4, e.targetId());
            }
            ps.setString(5, e.details());
            ps.setObject(6, e.createdAt());
        });
    }

    @Override
    public List<AuditView> find(String action, int limit) {
        String filter = action == null ? "" : action;
        return db.query("SELECT a.id, CONCAT(u.first_name, ' ', u.last_name) AS admin_name, a.action, a.target_type, "
                + "a.target_id, a.details, a.created_at FROM admin_audit_log a JOIN users u ON u.id = a.admin_id "
                + "WHERE (? = '' OR a.action = ?) ORDER BY a.created_at DESC, a.id DESC LIMIT ?", ps -> {
            ps.setString(1, filter);
            ps.setString(2, filter);
            ps.setInt(3, limit);
        }, rs -> {
            long targetId = rs.getLong("target_id");
            Long target = rs.wasNull() ? null : targetId;
            return new AuditView(rs.getLong("id"), rs.getString("admin_name"), rs.getString("action"),
                    rs.getString("target_type"), target, rs.getString("details"),
                    rs.getObject("created_at", LocalDateTime.class));
        });
    }

    @Override
    public List<String> actions() {
        return db.query("SELECT DISTINCT action FROM admin_audit_log ORDER BY action", Database.NO_PARAMS,
                rs -> rs.getString("action"));
    }
}
