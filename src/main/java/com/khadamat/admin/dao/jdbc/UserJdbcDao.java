/*
 * Projet : KHADAMAT
 * Fichier : UserJdbcDao.java
 * Description : Implementation JDBC de UserDao (requetes preparees sur la table users)
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.dao.jdbc;

import com.khadamat.admin.dao.UserDao;
import com.khadamat.admin.db.Database;
import com.khadamat.admin.model.Role;
import com.khadamat.admin.model.User;
import com.khadamat.admin.model.UserStatus;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.Optional;

public class UserJdbcDao implements UserDao {

    private static final String SELECT = "SELECT id, role, first_name, last_name, email, phone, password_hash, "
            + "status, failed_login_attempts, locked_until FROM users ";

    private final Database db;

    public UserJdbcDao(Database db) {
        this.db = db;
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return db.queryOne(SELECT + "WHERE email = ?", ps -> ps.setString(1, email), UserJdbcDao::map);
    }

    @Override
    public void updateLoginState(long userId, int failedAttempts, LocalDateTime lockedUntil) {
        db.update("UPDATE users SET failed_login_attempts = ?, locked_until = ? WHERE id = ?", ps -> {
            ps.setInt(1, failedAttempts);
            if (lockedUntil == null) {
                ps.setNull(2, Types.TIMESTAMP);
            } else {
                ps.setObject(2, lockedUntil);
            }
            ps.setLong(3, userId);
        });
    }

    static User map(ResultSet rs) throws SQLException {
        return new User(rs.getLong("id"), Role.valueOf(rs.getString("role")), rs.getString("first_name"),
                rs.getString("last_name"), rs.getString("email"), rs.getString("phone"),
                rs.getString("password_hash"), UserStatus.valueOf(rs.getString("status")),
                rs.getInt("failed_login_attempts"), rs.getObject("locked_until", LocalDateTime.class));
    }
}
