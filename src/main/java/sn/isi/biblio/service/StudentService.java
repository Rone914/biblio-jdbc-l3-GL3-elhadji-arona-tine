package sn.isi.biblio.service;

import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.dao.*;
import sn.isi.biblio.exception.*;
import sn.isi.biblio.model.*;

public class StudentService extends CrudService<Student> {
    private final StudentDao students = new StudentDaoImpl();
    public StudentService() { super(new StudentDaoImpl()); }

    public List<Student> search(String k) { return students.search(k); }
    @Override protected void validate(Student s) {
        required(s.getStudentNumber(), s.getLastName(), s.getFirstName(), s.getEmail(), s.getLevel());
        if (!s.getLevel().matches("L[123]|M[12]")) throw new BusinessRuleException("Niveau attendu : L1 à M2");
    }
}
