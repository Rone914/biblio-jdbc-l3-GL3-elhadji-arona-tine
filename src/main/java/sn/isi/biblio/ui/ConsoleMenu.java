package sn.isi.biblio.ui;

import java.util.*;
import java.util.function.Consumer;
import sn.isi.biblio.exception.*;
import sn.isi.biblio.model.*;
import sn.isi.biblio.service.*;

public class ConsoleMenu {
    private final Scanner in = new Scanner(System.in);
    private final CategoryService categories = new CategoryService();
    private final AuthorService authors = new AuthorService();
    private final BookService books = new BookService();
    private final StudentService students = new StudentService();
    private final LoanService loans = new LoanService();
    private final StatisticsService stats = new StatisticsService();

    public void start() {
        while (true) {
            System.out.println("\n1.Catégories 2.Auteurs 3.Livres 4.Étudiants 5.Emprunts 6.Statistiques 0.Quitter");
            try {
                switch (askInt("Choix")) {
                    case 1 -> crud(categories, new Category(), this::fill, "5.Nombre de livres",
                            c -> show(categories.withBookCount()));
                    case 2 -> crud(authors, new Author(), this::fill, "5.Chercher 6.Livres d'un auteur",
                            c -> { if (c == 5) show(authors.search(ask("Nom", null))); else show(authors.books(askInt("Id auteur"))); });
                    case 3 -> crud(books, new Book(), this::fill, "5.Chercher 6.Détail",
                            c -> { if (c == 5) show(books.search(ask("Titre, ISBN, auteur ou catégorie", null))); else System.out.println(books.get(askInt("Id"))); });
                    case 4 -> crud(students, new Student(), this::fill, "5.Chercher 6.Historique",
                            c -> { if (c == 5) show(students.search(ask("Matricule ou nom", null))); else show(loans.history(askInt("Id étudiant"))); });
                    case 5 -> loanMenu();
                    case 6 -> {
                        System.out.println("-- Top livres"); show(stats.topBooks());
                        System.out.println("-- Emprunts par catégorie"); show(stats.loansByCategory());
                        System.out.println("-- Top étudiants"); show(stats.topStudents());
                        System.out.println("-- Occupation"); show(stats.occupancy());
                    }
                    case 0 -> { return; }
                    default -> System.out.println("Choix invalide");
                }
            } catch (BusinessRuleException | DaoException e) {
                System.out.println("Erreur : " + e.getMessage());
            }
        }
    }

    private <T> void crud(CrudService<T> service, T blank, Consumer<T> form, String extra, Consumer<Integer> other) {
        System.out.println("1.Lister 2.Ajouter 3.Modifier 4.Supprimer " + extra);
        int c = askInt("Choix");
        switch (c) {
            case 1 -> show(service.all());
            case 2 -> { form.accept(blank); service.add(blank); System.out.println("Ajouté"); }
            case 3 -> { T e = service.get(askInt("Id")); form.accept(e); service.edit(e); System.out.println("Modifié"); }
            case 4 -> { service.delete(askInt("Id")); System.out.println("Supprimé"); }
            case 5, 6 -> other.accept(c);
            default -> System.out.println("Choix invalide");
        }
    }

    private void loanMenu() {
        System.out.println("1.Emprunter 2.Retourner 3.En cours 4.En retard");
        switch (askInt("Choix")) {
            case 1 -> {
                Loan l = loans.borrowBook(askInt("Id étudiant"), askInt("Id livre"));
                System.out.println("Emprunt " + l.getId() + " à rendre le " + l.getDueDate());
            }
            case 2 -> System.out.println("Retour enregistré. Pénalité : " + loans.returnBook(askInt("Id emprunt")) + " FCFA");
            case 3 -> show(loans.active());
            case 4 -> loans.overdue().forEach(l -> System.out.println(l + " | " + loans.daysLate(l) + " jour(s) de retard"));
            default -> System.out.println("Choix invalide");
        }
    }

    // Entrée vide = on garde l'ancienne valeur
    private void fill(Category c) { c.setLabel(ask("Libellé", c.getLabel())); }
    private void fill(Author a) {
        a.setLastName(ask("Nom", a.getLastName()));
        a.setFirstName(ask("Prénom", a.getFirstName()));
        a.setNationality(ask("Nationalité", a.getNationality()));
    }
    private void fill(Book b) {
        int borrowed = b.getTotalCopies() - b.getAvailableCopies();
        b.setIsbn(ask("ISBN", b.getIsbn()));
        b.setTitle(ask("Titre", b.getTitle()));
        b.setPublicationYear(askInt("Année"));
        b.setPublisher(ask("Éditeur", b.getPublisher()));
        b.setPageCount(askInt("Pages"));
        b.setTotalCopies(askInt("Exemplaires"));
        b.setAvailableCopies(b.getTotalCopies() - borrowed);
        b.setCategory(categories.get(askInt("Id catégorie")));
        b.setAuthor(authors.get(askInt("Id auteur")));
    }
    private void fill(Student s) {
        s.setStudentNumber(ask("Matricule", s.getStudentNumber()));
        s.setLastName(ask("Nom", s.getLastName()));
        s.setFirstName(ask("Prénom", s.getFirstName()));
        s.setEmail(ask("Email", s.getEmail()));
        s.setProgram(ask("Filière", s.getProgram()));
        s.setLevel(ask("Niveau (L1 à M2)", s.getLevel()));
    }

    private String ask(String label, String current) {
        System.out.print(label + (current == null ? "" : " [" + current + "]") + " : ");
        String v = in.nextLine().trim();
        return v.isEmpty() ? current : v;
    }
    private int askInt(String label) {
        while (true) {
            System.out.print(label + " : ");
            try { return Integer.parseInt(in.nextLine().trim()); }
            catch (NumberFormatException e) { System.out.println("Entre un nombre"); }
        }
    }
    private void show(List<?> list) {
        if (list.isEmpty()) System.out.println("Aucun résultat");
        list.forEach(System.out::println);
    }
}
