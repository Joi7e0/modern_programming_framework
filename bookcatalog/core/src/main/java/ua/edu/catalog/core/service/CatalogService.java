package ua.edu.catalog.core.service;

import ua.edu.catalog.core.error.NotFoundException;
import ua.edu.catalog.core.error.ValidationException;
import ua.edu.catalog.core.model.Book;
import ua.edu.catalog.core.page.Page;
import ua.edu.catalog.core.page.PageRequest;
import ua.edu.catalog.core.port.CatalogRepositoryPort;

import jakarta.annotation.security.RolesAllowed;
import jakarta.transaction.Transactional;

import java.util.Objects;

/**
 * Сценарії роботи з каталогом: пошук з пагінацією, отримання, додавання і видалення книги.
 * Лаба 8: методи, що змінюють дані, позначені стандартною анотацією jakarta.transaction.Transactional
 * (core не залежить від Spring, але Spring виконує такі методи в транзакції).
 * Лаба 9: додавати і видаляти книги може лише ADMIN - стандартна анотація RolesAllowed,
 * Spring Security перевіряє її (method security, jsr250).
 */
public class CatalogService {

    public static final int MAX_QUERY_LENGTH = 100;
    public static final int TITLE_MAX = 200;
    public static final int AUTHOR_MAX = 120;
    public static final int DESCRIPTION_MAX = 2000;
    public static final int YEAR_MIN = 1;
    public static final int YEAR_MAX = 2100;

    private final CatalogRepositoryPort catalog;

    public CatalogService(CatalogRepositoryPort catalog) {
        this.catalog = Objects.requireNonNull(catalog, "catalog");
    }

    public Page<Book> search(String query, PageRequest request) {
        Objects.requireNonNull(request, "request");
        return catalog.search(normalizeQuery(query), request);
    }

    public Book getBook(long id) {
        if (id <= 0) {
            throw new ValidationException("book id must be a positive number");
        }
        return catalog.findById(id)
                .orElseThrow(() -> new NotFoundException("Book " + id + " not found"));
    }

    /** Додає книгу. Пробіли по краях обрізаються, порожній опис зберігається як null. */
    @Transactional
    @RolesAllowed(UserService.ROLE_ADMIN)
    public Book addBook(String title, String author, int year, String description) {
        String t = required(title, "title", TITLE_MAX);
        String a = required(author, "author", AUTHOR_MAX);
        if (year < YEAR_MIN || year > YEAR_MAX) {
            throw new ValidationException("year must be between " + YEAR_MIN + " and " + YEAR_MAX);
        }
        String d = description == null || description.isBlank() ? null : description.strip();
        if (d != null && d.length() > DESCRIPTION_MAX) {
            throw new ValidationException("description must be at most " + DESCRIPTION_MAX + " characters");
        }
        return catalog.save(t, a, year, d);
    }

    /** Видаляє книгу; її відгуки видаляються каскадом. */
    @Transactional
    @RolesAllowed(UserService.ROLE_ADMIN)
    public Book deleteBook(long id) {
        Book book = getBook(id);
        if (!catalog.deleteById(id)) {
            throw new NotFoundException("Book " + id + " not found");
        }
        return book;
    }

    private static String required(String value, String field, int max) {
        String v = value == null ? "" : value.strip();
        if (v.isEmpty()) {
            throw new ValidationException(field + " is required");
        }
        if (v.length() > max) {
            throw new ValidationException(field + " must be at most " + max + " characters");
        }
        return v;
    }

    static String normalizeQuery(String query) {
        if (query == null || query.isBlank()) {
            return null;
        }
        String q = query.strip();
        if (q.length() > MAX_QUERY_LENGTH) {
            throw new ValidationException("q must be at most " + MAX_QUERY_LENGTH + " characters");
        }
        return q;
    }
}
