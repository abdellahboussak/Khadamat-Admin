/*
 * Projet : KHADAMAT
 * Fichier : NotificationJdbcDao.java
 * Description : Implementation JDBC de NotificationDao (table notifications)
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.dao.jdbc;

import com.khadamat.admin.dao.NotificationDao;
import com.khadamat.admin.db.Database;

public class NotificationJdbcDao implements NotificationDao {

    private final Database db;

    public NotificationJdbcDao(Database db) {
        this.db = db;
    }

    @Override
    public void insert(long userId, String type, String title, String body) {
        db.update("INSERT INTO notifications (user_id, type, title, body) VALUES (?, ?, ?, ?)", ps -> {
            ps.setLong(1, userId);
            ps.setString(2, type);
            ps.setString(3, title);
            ps.setString(4, body);
        });
    }
}
