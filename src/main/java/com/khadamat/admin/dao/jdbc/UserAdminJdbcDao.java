/*
 * Projet : KHADAMAT
 * Fichier : UserAdminJdbcDao.java
 * Description : Implementation JDBC de UserAdminDao
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.dao.jdbc;

import com.khadamat.admin.dao.UserAdminDao;
import com.khadamat.admin.db.Database;
import com.khadamat.admin.model.Role;
import com.khadamat.admin.model.UserStatus;
import com.khadamat.admin.model.UserSummary;
import com.khadamat.admin.util.SqlText;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class UserAdminJdbcDao implements UserAdminDao {

    private static final String SELECT = "SELECT id, role, first_name, last_name, email, phone, status, "
            + "failed_login_attempts, locked_until, created_at FROM users ";

    private final Database db;

    public UserAdminJdbcDao(Database db) {
        this.db = db;
    }

    @Override
    public List<UserSummary> search(String text, Role role, UserStatus status) {
        String pattern = SqlText.likeContains(text);
        return db.query(SELECT + "WHERE (? IS NULL OR role = ?) AND (? IS NULL OR status = ?) "
                + "AND (? = '' OR CONCAT(first_name, ' ', last_name) LIKE ? OR email LIKE ? OR phone LIKE ?) "
                + "ORDER BY id LIMIT 500", ps -> {
            String roleName = role == null ? null : role.name();
            String statusName = status == null ? null : status.name();
            ps.setString(1, roleName);
            ps.setString(2, roleName);
            ps.setString(3, statusName);
            ps.setString(4, statusName);
            ps.setString(5, text);
            ps.setString(6, pattern);
            ps.setString(7, pattern);
            ps.setString(8, pattern);
        }, UserAdminJdbcDao::map);
    }

    @Override
    public Optional<UserSummary> findById(long userId) {
        return db.queryOne(SELECT + "WHERE id = ?", ps -> ps.setLong(1, userId), UserAdminJdbcDao::map);
    }

    @Override
    public int updateStatus(long userId, UserStatus status) {
        return db.update("UPDATE users SET status = ? WHERE id = ?", ps -> {
            ps.setString(1, status.name());
            ps.setLong(2, userId);
        });
    }

    @Override
    public int revokeRefreshTokens(long userId) {
        return db.update("UPDATE refresh_tokens SET revoked = TRUE WHERE user_id = ? AND revoked = FALSE",
                ps -> ps.setLong(1, userId));
    }

    private static UserSummary map(ResultSet rs) throws SQLException {
        return new UserSummary(rs.getLong("id"), Role.valueOf(rs.getString("role")), rs.getString("first_name"),
                rs.getString("last_name"), rs.getString("email"), rs.getString("phone"),
                UserStatus.valueOf(rs.getString("status")), rs.getInt("failed_login_attempts"),
                rs.getObject("locked_until", LocalDateTime.class), rs.getObject("created_at", LocalDateTime.class));
    }
}
