/*
 * Projet : KHADAMAT
 * Fichier : MessageJdbcDao.java
 * Description : Implementation JDBC de MessageDao (lecture seule)
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.dao.jdbc;

import com.khadamat.admin.dao.MessageDao;
import com.khadamat.admin.db.Database;
import com.khadamat.admin.model.ChatMessage;

import java.time.LocalDateTime;
import java.util.List;

public class MessageJdbcDao implements MessageDao {

    private final Database db;

    public MessageJdbcDao(Database db) {
        this.db = db;
    }

    @Override
    public List<ChatMessage> findByBooking(long bookingId) {
        return db.query("SELECT CONCAT(u.first_name, ' ', u.last_name) AS sender, m.body, m.sent_at "
                + "FROM messages m JOIN users u ON u.id = m.sender_id WHERE m.booking_id = ? ORDER BY m.id",
                ps -> ps.setLong(1, bookingId),
                rs -> new ChatMessage(rs.getString("sender"), rs.getString("body"),
                        rs.getObject("sent_at", LocalDateTime.class)));
    }
}
