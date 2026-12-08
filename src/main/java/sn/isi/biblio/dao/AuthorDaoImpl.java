package sn.isi.biblio.dao;

import java.sql.*;
import java.time.LocalDate;
import java.util.*;
import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.*;

public class AuthorDaoImpl extends AbstractDao<Author> implements AuthorDao {
    @Override protected String table() { return "author"; }
    @Override protected String select() { return "SELECT t.* FROM author t"; }
    @Override protected RowMapper<Author> mapper() { return this::mapRow; }

    private Author mapRow(ResultSet rs) throws SQLException {
        return new Author(rs.getInt("id"), rs.getString("last_name"), rs.getString("first_name"), rs.getString("nationality"));
    }

    @Override public Author save(Author a) {
        a.setId(insert("INSERT INTO author(last_name, first_name, nationality) VALUES (?, ?, ?)",
            a.getLastName(), a.getFirstName(), a.getNationality()));
        return a;
    }
    @Override public boolean update(Author a) {
        return execute("UPDATE author SET last_name = ?, first_name = ?, nationality = ? WHERE id = ?",
            a.getLastName(), a.getFirstName(), a.getNationality(), a.getId()) == 1;
    }
    @Override public List<Author> findByName(String keyword) {
        return query(mapper(), select() + " WHERE LOWER(t.last_name) LIKE LOWER(?)", "%" + keyword + "%");
    }
}
