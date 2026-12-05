/*
 * Projet : KHADAMAT
 * Fichier : Database.java
 * Description : Acces SQL de bas niveau : requetes preparees, mapping des lignes et transactions (commit/rollback)
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.db;

import com.khadamat.admin.exception.DataAccessException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Tous les DAO passent par cette classe. Hors transaction, chaque appel ouvre puis ferme sa connexion
 * (try-with-resources). Dans inTransaction(), tous les appels du meme thread partagent UNE connexion :
 * commit si tout reussit, rollback a la premiere exception.
 */
public class Database implements TransactionRunner {

    @FunctionalInterface
    public interface StatementBinder {
        void bind(PreparedStatement ps) throws SQLException;
    }

    @FunctionalInterface
    public interface RowMapper<T> {
        T map(ResultSet rs) throws SQLException;
    }

    @FunctionalInterface
    private interface SqlFunction<R> {
        R apply(Connection connection) throws SQLException;
    }

    public static final StatementBinder NO_PARAMS = ps -> { };

    private final ConnectionFactory factory;
    private final ThreadLocal<Connection> current = new ThreadLocal<>();

    public Database(ConnectionFactory factory) {
        this.factory = factory;
    }

    public <T> List<T> query(String sql, StatementBinder binder, RowMapper<T> mapper) {
        return execute(sql, connection -> {
            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                binder.bind(ps);
                try (ResultSet rs = ps.executeQuery()) {
                    List<T> rows = new ArrayList<>();
                    while (rs.next()) {
                        rows.add(mapper.map(rs));
                    }
                    return rows;
                }
            }
        });
    }

    public <T> Optional<T> queryOne(String sql, StatementBinder binder, RowMapper<T> mapper) {
        return query(sql, binder, mapper).stream().findFirst();
    }

    /** @return nombre de lignes modifiees */
    public int update(String sql, StatementBinder binder) {
        return execute(sql, connection -> {
            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                binder.bind(ps);
                return ps.executeUpdate();
            }
        });
    }

    /** @return la cle auto-incrementee generee */
    public long insert(String sql, StatementBinder binder) {
        return execute(sql, connection -> {
            try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                binder.bind(ps);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    return keys.next() ? keys.getLong(1) : 0L;
                }
            }
        });
    }

    @Override
    public <T> T inTransaction(Supplier<T> work) {
        if (current.get() != null) {
            return work.get(); // deja dans une transaction : on la rejoint
        }
        try (Connection connection = factory.open()) {
            connection.setAutoCommit(false);
            current.set(connection);
            try {
                T result = work.get();
                connection.commit();
                return result;
            } catch (RuntimeException | Error e) {
                rollbackQuietly(connection);
                throw e;
            } finally {
                current.remove();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Erreur lors de la transaction.", e);
        }
    }

    private <R> R execute(String sql, SqlFunction<R> function) {
        Connection shared = current.get();
        try {
            if (shared != null) {
                return function.apply(shared);
            }
            try (Connection connection = factory.open()) {
                return function.apply(connection);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Erreur d'accès à la base de données.", e);
        }
    }

    private static void rollbackQuietly(Connection connection) {
        try {
            connection.rollback();
        } catch (SQLException ignored) {
            // la connexion est de toute facon fermee juste apres
        }
    }
}
