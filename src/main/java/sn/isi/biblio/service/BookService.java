package sn.isi.biblio.service;

import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.dao.*;
import sn.isi.biblio.exception.*;
import sn.isi.biblio.model.*;

public class BookService extends CrudService<Book> {
    private final BookDao books = new BookDaoImpl();
    public BookService() { super(new BookDaoImpl()); }

    public List<Book> search(String k) { return books.search(k); }
    @Override protected void validate(Book b) {
        required(b.getIsbn(), b.getTitle());
        if (b.getPageCount() <= 0) throw new BusinessRuleException("Le nombre de pages doit être positif");
        if (b.getAvailableCopies() < 0 || b.getTotalCopies() < 0)
            throw new BusinessRuleException("Nombre d'exemplaires invalide (certains sont peut-être empruntés)");
    }
    @Override public void delete(int id) {
        if (new LoanDaoImpl().findActive().stream().anyMatch(l -> l.getBook().getId() == id))
            throw new BusinessRuleException("Suppression refusée : un emprunt est en cours");
        super.delete(id);
    }
}
