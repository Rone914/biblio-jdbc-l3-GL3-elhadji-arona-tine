package sn.isi.biblio.service;

import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.dao.*;
import sn.isi.biblio.exception.*;
import sn.isi.biblio.model.*;

public class AuthorService extends CrudService<Author> {
    private final AuthorDao authors = new AuthorDaoImpl();
    public AuthorService() { super(new AuthorDaoImpl()); }

    public List<Author> search(String k) { return authors.findByName(k); }
    public List<Book> books(int authorId) { return new BookDaoImpl().findByAuthor(authorId); }
    @Override protected void validate(Author a) { required(a.getLastName()); }
}
