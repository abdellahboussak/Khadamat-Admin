/*
 * Projet : KHADAMAT
 * Fichier : CategoryJdbcDao.java
 * Description : Implementation JDBC de CategoryDao
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.dao.jdbc;

import com.khadamat.admin.dao.CategoryDao;
import com.khadamat.admin.db.Database;
import com.khadamat.admin.model.CategoryView;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.List;
import java.util.Optional;

public class CategoryJdbcDao implements CategoryDao {

    private static final String SELECT = "SELECT c.id, c.name_fr, c.name_ar, c.description, c.icon, c.is_active, "
            + "(SELECT COUNT(*) FROM services s WHERE s.category_id = c.id) AS service_count FROM categories c ";

    private final Database db;

    public CategoryJdbcDao(Database db) {
        this.db = db;
    }

    @Override
    public List<CategoryView> findAll() {
        return db.query(SELECT + "ORDER BY c.id", Database.NO_PARAMS, CategoryJdbcDao::map);
    }

    @Override
    public Optional<CategoryView> findById(int categoryId) {
        return db.queryOne(SELECT + "WHERE c.id = ?", ps -> ps.setInt(1, categoryId), CategoryJdbcDao::map);
    }

    @Override
    public boolean nameExists(String nameFr, int excludeId) {
        return !db.query("SELECT 1 FROM categories WHERE name_fr = ? AND id <> ?", ps -> {
            ps.setString(1, nameFr);
            ps.setInt(2, excludeId);
        }, rs -> 1).isEmpty();
    }

    @Override
    public int insert(String nameFr, String nameAr, String description, String icon) {
        return (int) db.insert("INSERT INTO categories (name_fr, name_ar, description, icon) VALUES (?, ?, ?, ?)",
                ps -> bindText(ps, nameFr, nameAr, description, icon));
    }

    @Override
    public int update(int categoryId, String nameFr, String nameAr, String description, String icon) {
        return db.update("UPDATE categories SET name_fr = ?, name_ar = ?, description = ?, icon = ? WHERE id = ?",
                ps -> {
                    bindText(ps, nameFr, nameAr, description, icon);
                    ps.setInt(5, categoryId);
                });
    }

    @Override
    public int setActive(int categoryId, boolean active) {
        return db.update("UPDATE categories SET is_active = ? WHERE id = ?", ps -> {
            ps.setBoolean(1, active);
            ps.setInt(2, categoryId);
        });
    }

    private static void bindText(java.sql.PreparedStatement ps, String nameFr, String nameAr, String description,
                                 String icon) throws SQLException {
        ps.setString(1, nameFr);
        optional(ps, 2, nameAr);
        optional(ps, 3, description);
        optional(ps, 4, icon);
    }

    private static void optional(java.sql.PreparedStatement ps, int index, String value) throws SQLException {
        if (value == null) {
            ps.setNull(index, Types.VARCHAR);
        } else {
            ps.setString(index, value);
        }
    }

    private static CategoryView map(ResultSet rs) throws SQLException {
        return new CategoryView(rs.getInt("id"), rs.getString("name_fr"), rs.getString("name_ar"),
                rs.getString("description"), rs.getString("icon"), rs.getBoolean("is_active"),
                rs.getInt("service_count"));
    }
}
