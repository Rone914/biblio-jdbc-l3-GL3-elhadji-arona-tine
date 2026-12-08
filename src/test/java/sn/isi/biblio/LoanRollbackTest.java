package sn.isi.biblio;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import sn.isi.biblio.dao.*;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.model.*;
import sn.isi.biblio.service.LoanService;

class LoanRollbackTest {
    @Test
    void empruntRefuseEstAnnule() {
        var categories = new CategoryDaoImpl();
        var authors = new AuthorDaoImpl();
        var books = new BookDaoImpl();
        var students = new StudentDaoImpl();
        var loans = new LoanService();
        String key = "T" + System.currentTimeMillis();

        Category c = categories.save(new Category(0, key));
        Author a = authors.save(new Author(0, key, "Test", "Test"));
        Book b = books.save(new Book(0, key, "Livre épuisé", 2026, "Test", 10, 0, 0, c, a));
        Student s = students.save(new Student(0, key, "Test", "Test", key + "@test.sn", "GL", "L3"));
        try {
            // Le prêt est inséré, puis le stock échoue : le rollback doit l'effacer
            assertThrows(BusinessRuleException.class, () -> loans.borrowBook(s.getId(), b.getId()));
            assertTrue(loans.history(s.getId()).isEmpty());
        } finally {
            students.deleteById(s.getId());
            books.deleteById(b.getId());
            authors.deleteById(a.getId());
            categories.deleteById(c.getId());
        }
    }
}
