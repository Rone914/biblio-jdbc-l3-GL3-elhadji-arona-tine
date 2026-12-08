package sn.isi.biblio.dao;

import java.sql.*;
import java.time.LocalDate;
import java.util.*;
import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.*;

public interface LoanDao extends GenericDao<Loan, Integer> {
    Loan save(Connection cnx, Loan loan);
    boolean markReturned(Connection cnx, int loanId, LocalDate date, int penalty);
    List<Loan> findActive();
    List<Loan> findOverdue();
    List<Loan> findByStudent(int studentId);
    int countActive(Connection cnx, int studentId);
    int countOverdue(Connection cnx, int studentId);
}
