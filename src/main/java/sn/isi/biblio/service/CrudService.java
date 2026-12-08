package sn.isi.biblio.service;

import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.dao.*;
import sn.isi.biblio.exception.*;
import sn.isi.biblio.model.*;

public class CrudService<T> {
    private final GenericDao<T, Integer> dao;
    public CrudService(GenericDao<T, Integer> dao) { this.dao = dao; }

    public T get(int id) {
        return dao.findById(id).orElseThrow(() -> new BusinessRuleException("Aucun élément avec l'id " + id));
    }
    public List<T> all() { return dao.findAll(); }
    public void add(T e) { validate(e); dao.save(e); }
    public void edit(T e) { validate(e); dao.update(e); }
    public void delete(int id) { get(id); dao.deleteById(id); }
    protected void validate(T e) { }

    protected void required(String... values) {
        for (String v : values)
            if (v == null || v.isBlank()) throw new BusinessRuleException("Champ obligatoire vide");
    }
}
