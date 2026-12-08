package sn.isi.biblio.dao;

import java.sql.*;
import java.time.LocalDate;
import java.util.*;
import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.*;

public interface BookDao extends GenericDao<Book, Integer> {
    List<Book> search(String keyword);
    List<Book> findByAuthor(int authorId);
    boolean decrementAvailableCopies(Connection cnx, int bookId);
    boolean incrementAvailableCopies(Connection cnx, int bookId);
}
