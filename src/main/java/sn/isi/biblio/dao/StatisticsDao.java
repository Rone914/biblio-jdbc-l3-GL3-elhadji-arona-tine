package sn.isi.biblio.dao;

import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.dao.*;
import sn.isi.biblio.exception.*;
import sn.isi.biblio.model.*;

public class StatisticsDao {
    public List<String> rows(String sql) {
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<String> list = new ArrayList<>();
            while (rs.next()) list.add(rs.getString(1) + " : " + rs.getString(2));
            return list;
        } catch (SQLException e) {
            throw new DaoException("Statistiques indisponibles", e);
        }
    }
    public List<String> topBooks() {
        return rows("SELECT b.title, COUNT(l.id) FROM book b JOIN loan l ON l.book_id = b.id GROUP BY b.id, b.title ORDER BY COUNT(l.id) DESC LIMIT 5");
    }
    public List<String> loansByCategory() {
        return rows("SELECT c.label, COUNT(l.id) FROM category c LEFT JOIN book b ON b.category_id = c.id LEFT JOIN loan l ON l.book_id = b.id GROUP BY c.id, c.label ORDER BY COUNT(l.id) DESC");
    }
    public List<String> topStudents() {
        return rows("SELECT CONCAT(s.first_name, ' ', s.last_name), COUNT(l.id) FROM student s JOIN loan l ON l.student_id = s.id GROUP BY s.id, s.first_name, s.last_name ORDER BY COUNT(l.id) DESC LIMIT 5");
    }
    public List<String> occupancy() {
        return rows("SELECT 'Taux (%)', ROUND(100.0 * SUM(total_copies - available_copies) / NULLIF(SUM(total_copies), 0), 1) FROM book");
    }
}
