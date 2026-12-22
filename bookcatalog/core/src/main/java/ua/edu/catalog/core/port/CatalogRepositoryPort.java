package ua.edu.catalog.core.port;

import ua.edu.catalog.core.model.Book;
import ua.edu.catalog.core.page.Page;
import ua.edu.catalog.core.page.PageRequest;

import java.util.Optional;

/** Вихідний порт: звідки домен бере книги. Реалізація - у модулі persistence (JPA). */
public interface CatalogRepositoryPort {

    /** query == null означає «без фільтра»; інакше пошук без урахування регістру за назвою або автором. */
    Page<Book> search(String query, PageRequest request);

    Optional<Book> findById(long id);

    /** Зберігає нову книгу і повертає її з присвоєним id. */
    Book save(String title, String author, int year, String description);

    /** Видаляє книгу разом з її відгуками. false - книги не було. */
    boolean deleteById(long id);
}
