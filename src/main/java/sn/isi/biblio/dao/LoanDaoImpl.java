package sn.isi.biblio.dao;

import java.sql.*;
import java.time.LocalDate;
import java.util.*;
import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.*;

public class LoanDaoImpl extends AbstractDao<Loan> implements LoanDao {
    @Override protected String table() { return "loan"; }
    @Override protected String select() { return "SELECT t.*, s.last_name, b.title FROM loan t JOIN student s ON s.id = t.student_id JOIN book b ON b.id = t.book_id"; }
    @Override protected RowMapper<Loan> mapper() { return this::mapRow; }

    private Loan mapRow(ResultSet rs) throws SQLException {
        return new Loan(rs.getInt("id"), student(rs), book(rs), rs.getObject("loan_date", LocalDate.class),
            rs.getObject("due_date", LocalDate.class), rs.getObject("return_date", LocalDate.class), rs.getInt("penalty"));
    }

    private Student student(ResultSet rs) throws SQLException {
        Student s = new Student();
        s.setId(rs.getInt("student_id"));
        s.setLastName(rs.getString("last_name"));
        return s;
    }
    private Book book(ResultSet rs) throws SQLException {
        Book b = new Book();
        b.setId(rs.getInt("book_id"));
        b.setTitle(rs.getString("title"));
        return b;
    }
    private static final String INSERT = "INSERT INTO loan(student_id, book_id, loan_date, due_date) VALUES (?,?,?,?)";

    @Override public Loan save(Loan l) {
        l.setId(insert(INSERT, l.getStudent().getId(), l.getBook().getId(), l.getLoanDate(), l.getDueDate()));
        return l;
    }
    @Override public Loan save(Connection cnx, Loan l) {
        l.setId(insert(cnx, INSERT, l.getStudent().getId(), l.getBook().getId(), l.getLoanDate(), l.getDueDate()));
        return l;
    }
    @Override public boolean update(Loan l) {
        return execute("UPDATE loan SET due_date=?, return_date=?, penalty=? WHERE id=?",
            l.getDueDate(), l.getReturnDate(), l.getPenalty(), l.getId()) == 1;
    }
    @Override public boolean markReturned(Connection cnx, int loanId, LocalDate date, int penalty) {
        return execute(cnx, "UPDATE loan SET return_date=?, penalty=? WHERE id=? AND return_date IS NULL", date, penalty, loanId) == 1;
    }
    @Override public List<Loan> findActive() {
        return query(mapper(), select() + " WHERE t.return_date IS NULL ORDER BY t.due_date");
    }
    @Override public List<Loan> findOverdue() {
        return query(mapper(), select() + " WHERE t.return_date IS NULL AND t.due_date < CURRENT_DATE ORDER BY t.due_date");
    }
    @Override public List<Loan> findByStudent(int studentId) {
        return query(mapper(), select() + " WHERE t.student_id = ? ORDER BY t.loan_date", studentId);
    }
    @Override public int countActive(Connection cnx, int studentId) {
        return query(cnx, rs -> rs.getInt(1), "SELECT COUNT(*) FROM loan WHERE student_id = ? AND return_date IS NULL", studentId).get(0);
    }
    @Override public int countOverdue(Connection cnx, int studentId) {
        return query(cnx, rs -> rs.getInt(1), "SELECT COUNT(*) FROM loan WHERE student_id = ? AND return_date IS NULL AND due_date < CURRENT_DATE", studentId).get(0);
    }
}
