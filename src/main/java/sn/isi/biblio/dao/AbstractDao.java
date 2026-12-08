package sn.isi.biblio.dao;

import java.sql.*;
import java.time.LocalDate;
import java.util.*;
import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.*;

// Code JDBC commun à tous les DAO
public abstract class AbstractDao<T> implements GenericDao<T, Integer> {
    protected abstract String table();
    protected abstract String select();
    protected abstract RowMapper<T> mapper();

    protected <R> List<R> query(Connection cnx, RowMapper<R> m, String sql, Object... params) {
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                List<R> list = new ArrayList<>();
                while (rs.next()) list.add(m.map(rs));
                return list;
            }
        } catch (SQLException e) {
            throw new DaoException("Lecture impossible", e);
        }
    }

    protected <R> List<R> query(RowMapper<R> m, String sql, Object... params) {
        try (Connection cnx = DatabaseConnection.getConnection()) {
            return query(cnx, m, sql, params);
        } catch (SQLException e) {
            throw new DaoException("Connexion impossible", e);
        }
    }

    protected int execute(Connection cnx, String sql, Object... params) {
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            bind(ps, params);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Opération refusée (doublon ou élément encore utilisé)", e);
        }
    }

    protected int execute(String sql, Object... params) {
        try (Connection cnx = DatabaseConnection.getConnection()) {
            return execute(cnx, sql, params);
        } catch (SQLException e) {
            throw new DaoException("Connexion impossible", e);
        }
    }

    protected int insert(Connection cnx, String sql, Object... params) {
        try (PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, params);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        } catch (SQLException e) {
            throw new DaoException("Ajout impossible (doublon ?)", e);
        }
    }

    protected int insert(String sql, Object... params) {
        try (Connection cnx = DatabaseConnection.getConnection()) {
            return insert(cnx, sql, params);
        } catch (SQLException e) {
            throw new DaoException("Connexion impossible", e);
        }
    }

    private void bind(PreparedStatement ps, Object[] params) throws SQLException {
        for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
    }

    @Override public Optional<T> findById(Integer id) {
        return query(mapper(), select() + " WHERE t.id = ?", id).stream().findFirst();
    }

    @Override public List<T> findAll() {
        return query(mapper(), select() + " ORDER BY t.id");
    }

    @Override public boolean deleteById(Integer id) {
        return execute("DELETE FROM " + table() + " WHERE id = ?", id) == 1;
    }
}
