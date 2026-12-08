package sn.isi.biblio.service;

import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.dao.*;
import sn.isi.biblio.exception.*;
import sn.isi.biblio.model.*;

public class StatisticsService {
    private final StatisticsDao dao = new StatisticsDao();
    public List<String> topBooks() { return dao.topBooks(); }
    public List<String> loansByCategory() { return dao.loansByCategory(); }
    public List<String> topStudents() { return dao.topStudents(); }
    public List<String> occupancy() { return dao.occupancy(); }
}
