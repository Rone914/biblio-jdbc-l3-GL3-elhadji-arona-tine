package sn.isi.biblio.service;

import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.dao.*;
import sn.isi.biblio.exception.*;
import sn.isi.biblio.model.*;

public class LoanService {
    private final LoanDao loans = new LoanDaoImpl();
    private final BookDao books = new BookDaoImpl();

    public Loan borrowBook(int studentId, int bookId) {
        try (Connection cnx = DatabaseConnection.getConnection()) {
            cnx.setAutoCommit(false);
            try {
                if (loans.countOverdue(cnx, studentId) > 0)
                    throw new BusinessRuleException("Cet étudiant a un emprunt en retard");
                if (loans.countActive(cnx, studentId) >= 3)
                    throw new BusinessRuleException("Cet étudiant a déjà 3 emprunts en cours");
                Student s = new Student();
                s.setId(studentId);
                Book b = new Book();
                b.setId(bookId);
                LocalDate today = LocalDate.now();
                Loan loan = loans.save(cnx, new Loan(0, s, b, today, today.plusDays(14), null, 0));
                if (!books.decrementAvailableCopies(cnx, bookId))
                    throw new BusinessRuleException("Aucun exemplaire disponible");
                cnx.commit();
                return loan;
            } catch (RuntimeException e) {
                cnx.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DaoException("Emprunt impossible", e);
        }
    }

    public int returnBook(int loanId) {
        Loan loan = loans.findById(loanId).orElseThrow(() -> new BusinessRuleException("Emprunt introuvable"));
        int penalty = (int) daysLate(loan) * 100;
        try (Connection cnx = DatabaseConnection.getConnection()) {
            cnx.setAutoCommit(false);
            try {
                if (!loans.markReturned(cnx, loanId, LocalDate.now(), penalty))
                    throw new BusinessRuleException("Ce livre a déjà été rendu");
                books.incrementAvailableCopies(cnx, loan.getBook().getId());
                cnx.commit();
                return penalty;
            } catch (RuntimeException e) {
                cnx.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DaoException("Retour impossible", e);
        }
    }

    public long daysLate(Loan l) { return Math.max(0, ChronoUnit.DAYS.between(l.getDueDate(), LocalDate.now())); }
    public List<Loan> active() { return loans.findActive(); }
    public List<Loan> overdue() { return loans.findOverdue(); }
    public List<Loan> history(int studentId) { return loans.findByStudent(studentId); }
}
