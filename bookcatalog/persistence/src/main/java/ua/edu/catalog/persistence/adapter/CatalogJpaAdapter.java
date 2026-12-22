package ua.edu.catalog.persistence.adapter;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ua.edu.catalog.core.model.Book;
import ua.edu.catalog.core.page.Page;
import ua.edu.catalog.core.page.PageRequest;
import ua.edu.catalog.core.port.CatalogRepositoryPort;
import ua.edu.catalog.persistence.entity.BookEntity;
import ua.edu.catalog.persistence.repository.BookRepository;

import java.util.Map;
import java.util.Optional;

/** Реалізація порту каталогу на Spring Data JPA. */
@Component
@Transactional(readOnly = true)
public class CatalogJpaAdapter implements CatalogRepositoryPort {

    /** Поле сортування з core -> властивість сутності. */
    private static final Map<String, String> SORT_PROPERTIES = Map.of(
            "id", "id", "title", "title", "author", "author", "year", "year");

    private final BookRepository books;

    public CatalogJpaAdapter(BookRepository books) {
        this.books = books;
    }

    @Override
    public Page<Book> search(String query, PageRequest request) {
        String property = SORT_PROPERTIES.get(request.sortField());
        if (property == null) {
            throw new IllegalArgumentException("Unsupported sort field: " + request.sortField());
        }
        Sort sort = Sort.by(request.ascending() ? Sort.Direction.ASC : Sort.Direction.DESC, property)
                .and(Sort.by("id"));
        // сторінки в core рахуються з 1, у Spring Data - з 0
        var pageable = org.springframework.data.domain.PageRequest.of(request.page() - 1, request.size(), sort);

        org.springframework.data.domain.Page<BookEntity> result = query == null
                ? books.findAll(pageable)
                : books.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(query, query, pageable);
        return Page.of(result.map(EntityMapper::toBook).getContent(), request, result.getTotalElements());
    }

    @Override
    public Optional<Book> findById(long id) {
        return books.findById(id).map(EntityMapper::toBook);
    }

    @Override
    @Transactional
    public Book save(String title, String author, int year, String description) {
        return EntityMapper.toBook(books.save(new BookEntity(title, author, year, description)));
    }

    /** Видалення книги: Hibernate спершу видаляє її відгуки (CascadeType.ALL), потім саму книгу. */
    @Override
    @Transactional
    public boolean deleteById(long id) {
        Optional<BookEntity> book = books.findById(id);
        book.ifPresent(books::delete);
        return book.isPresent();
    }
}
