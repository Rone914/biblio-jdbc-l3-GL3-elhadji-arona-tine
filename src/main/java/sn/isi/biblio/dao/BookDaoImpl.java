package sn.isi.biblio.dao;

import java.sql.*;
import java.time.LocalDate;
import java.util.*;
import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.*;

public class BookDaoImpl extends AbstractDao<Book> implements BookDao {
    @Override protected String table() { return "book"; }
    @Override protected String select() { return "SELECT t.*, c.label, a.last_name, a.first_name, a.nationality FROM book t JOIN category c ON c.id = t.category_id JOIN author a ON a.id = t.author_id"; }
    @Override protected RowMapper<Book> mapper() { return this::mapRow; }

    private Book mapRow(ResultSet rs) throws SQLException {
        return new Book(rs.getInt("id"), rs.getString("isbn"), rs.getString("title"), rs.getInt("publication_year"),
            rs.getString("publisher"), rs.getInt("page_count"), rs.getInt("total_copies"), rs.getInt("available_copies"),
            new Category(rs.getInt("category_id"), rs.getString("label")),
            new Author(rs.getInt("author_id"), rs.getString("last_name"), rs.getString("first_name"), rs.getString("nationality")));
    }

    @Override public Book save(Book b) {
        b.setId(insert("INSERT INTO book(isbn, title, publication_year, publisher, page_count, total_copies, available_copies, category_id, author_id) VALUES (?,?,?,?,?,?,?,?,?)",
            b.getIsbn(), b.getTitle(), b.getPublicationYear(), b.getPublisher(), b.getPageCount(),
            b.getTotalCopies(), b.getAvailableCopies(), b.getCategory().getId(), b.getAuthor().getId()));
        return b;
    }
    @Override public boolean update(Book b) {
        return execute("UPDATE book SET isbn=?, title=?, publication_year=?, publisher=?, page_count=?, total_copies=?, available_copies=?, category_id=?, author_id=? WHERE id=?",
            b.getIsbn(), b.getTitle(), b.getPublicationYear(), b.getPublisher(), b.getPageCount(),
            b.getTotalCopies(), b.getAvailableCopies(), b.getCategory().getId(), b.getAuthor().getId(), b.getId()) == 1;
    }
    @Override public List<Book> search(String keyword) {
        String k = "%" + keyword + "%";
        return query(mapper(), select() + " WHERE LOWER(t.title) LIKE LOWER(?) OR t.isbn LIKE ? OR LOWER(a.last_name) LIKE LOWER(?) OR LOWER(c.label) LIKE LOWER(?)", k, k, k, k);
    }
    @Override public List<Book> findByAuthor(int authorId) {
        return query(mapper(), select() + " WHERE t.author_id = ?", authorId);
    }
    @Override public boolean decrementAvailableCopies(Connection cnx, int bookId) {
        return execute(cnx, "UPDATE book SET available_copies = available_copies - 1 WHERE id = ? AND available_copies > 0", bookId) == 1;
    }
    @Override public boolean incrementAvailableCopies(Connection cnx, int bookId) {
        return execute(cnx, "UPDATE book SET available_copies = available_copies + 1 WHERE id = ?", bookId) == 1;
    }
}
