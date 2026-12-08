package sn.isi.biblio.service;

import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.dao.*;
import sn.isi.biblio.exception.*;
import sn.isi.biblio.model.*;

public class CategoryService extends CrudService<Category> {
    private final CategoryDao categories = new CategoryDaoImpl();
    public CategoryService() { super(new CategoryDaoImpl()); }

    public List<String> withBookCount() { return categories.countBooksByCategory(); }
    @Override protected void validate(Category c) { required(c.getLabel()); }
    @Override public void delete(int id) {
        if (new BookDaoImpl().findAll().stream().anyMatch(b -> b.getCategory().getId() == id))
            throw new BusinessRuleException("Suppression refusée : cette catégorie contient encore des livres");
        super.delete(id);
    }
}
