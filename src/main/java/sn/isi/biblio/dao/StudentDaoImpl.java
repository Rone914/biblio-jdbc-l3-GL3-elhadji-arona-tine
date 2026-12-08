package sn.isi.biblio.dao;

import java.sql.*;
import java.time.LocalDate;
import java.util.*;
import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.*;

public class StudentDaoImpl extends AbstractDao<Student> implements StudentDao {
    @Override protected String table() { return "student"; }
    @Override protected String select() { return "SELECT t.* FROM student t"; }
    @Override protected RowMapper<Student> mapper() { return this::mapRow; }

    private Student mapRow(ResultSet rs) throws SQLException {
        return new Student(rs.getInt("id"), rs.getString("student_number"), rs.getString("last_name"), rs.getString("first_name"),
            rs.getString("email"), rs.getString("program"), rs.getString("level"));
    }

    @Override public Student save(Student s) {
        s.setId(insert("INSERT INTO student(student_number, last_name, first_name, email, program, level) VALUES (?,?,?,?,?,?)",
            s.getStudentNumber(), s.getLastName(), s.getFirstName(), s.getEmail(), s.getProgram(), s.getLevel()));
        return s;
    }
    @Override public boolean update(Student s) {
        return execute("UPDATE student SET student_number=?, last_name=?, first_name=?, email=?, program=?, level=? WHERE id=?",
            s.getStudentNumber(), s.getLastName(), s.getFirstName(), s.getEmail(), s.getProgram(), s.getLevel(), s.getId()) == 1;
    }
    @Override public List<Student> search(String keyword) {
        return query(mapper(), select() + " WHERE t.student_number = ? OR LOWER(t.last_name) LIKE LOWER(?)", keyword, "%" + keyword + "%");
    }
}
