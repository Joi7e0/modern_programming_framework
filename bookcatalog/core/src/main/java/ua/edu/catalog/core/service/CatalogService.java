package ua.edu.catalog.core.service;

import ua.edu.catalog.core.error.NotFoundException;
import ua.edu.catalog.core.error.ValidationException;
import ua.edu.catalog.core.model.Book;
import ua.edu.catalog.core.page.Page;
import ua.edu.catalog.core.page.PageRequest;
import ua.edu.catalog.core.port.CatalogRepositoryPort;

import java.util.Objects;

/** Сценарії роботи з каталогом: пошук з пагінацією та отримання книги. */
public class CatalogService {

    public static final int MAX_QUERY_LENGTH = 100;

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
