package sn.isi.biblio.dao;

import java.sql.*;
import java.time.LocalDate;
import java.util.*;
import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.*;

public class CategoryDaoImpl extends AbstractDao<Category> implements CategoryDao {
    @Override protected String table() { return "category"; }
    @Override protected String select() { return "SELECT t.* FROM category t"; }
    @Override protected RowMapper<Category> mapper() { return this::mapRow; }

    private Category mapRow(ResultSet rs) throws SQLException {
        return new Category(rs.getInt("id"), rs.getString("label"));
    }

    @Override public Category save(Category c) {
        c.setId(insert("INSERT INTO category(label) VALUES (?)", c.getLabel()));
        return c;
    }
    @Override public boolean update(Category c) {
        return execute("UPDATE category SET label = ? WHERE id = ?", c.getLabel(), c.getId()) == 1;
    }
    @Override public List<String> countBooksByCategory() {
        return query(rs -> rs.getInt(1) + " - " + rs.getString(2) + " : " + rs.getInt(3) + " livre(s)",
            "SELECT c.id, c.label, COUNT(b.id) FROM category c LEFT JOIN book b ON b.category_id = c.id GROUP BY c.id, c.label ORDER BY c.id");
    }
}
