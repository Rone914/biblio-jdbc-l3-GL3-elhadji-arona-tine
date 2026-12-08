package sn.isi.biblio.dao;

import java.sql.*;
import java.time.LocalDate;
import java.util.*;
import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.*;

public interface StudentDao extends GenericDao<Student, Integer> {
    List<Student> search(String keyword);
}
