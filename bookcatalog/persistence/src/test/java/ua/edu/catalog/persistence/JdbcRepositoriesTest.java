package ua.edu.catalog.persistence;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ua.edu.catalog.core.model.Book;
import ua.edu.catalog.core.model.Comment;
import ua.edu.catalog.core.page.Page;
import ua.edu.catalog.core.page.PageRequest;
import ua.edu.catalog.core.port.CatalogRepositoryPort;
import ua.edu.catalog.core.port.CommentRepositoryPort;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Інтеграційні тести адаптерів на H2 в пам'яті. */
class JdbcRepositoriesTest {

    private JdbcRepositoryProvider provider;
    private CatalogRepositoryPort catalog;
    private CommentRepositoryPort comments;

    @BeforeEach
    void setUp() {
        provider = new JdbcRepositoryProvider("jdbc:h2:mem:" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1");
        catalog = provider.catalogRepository();
        comments = provider.commentRepository();
    }

    @AfterEach
    void tearDown() {
        provider.close();
    }

    @Test
    void paginatesAndSorts() {
        Page<Book> first = catalog.search(null, PageRequest.of(1, 10, "year,desc"));
        assertEquals(15, first.totalItems());
        assertEquals(2, first.totalPages());
        assertEquals(10, first.items().size());
        assertEquals(2018, first.items().get(0).year());

        Page<Book> second = catalog.search(null, PageRequest.of(2, 10, "year,desc"));
        assertEquals(5, second.items().size());
    }

    @Test
    void searchesByTitleOrAuthorIgnoringCase() {
        Page<Book> byAuthor = catalog.search("БАГРЯНИЙ", PageRequest.of(1, 10, "title"));
        assertEquals(List.of("Сад Гетсиманський", "Тигролови"),
                byAuthor.items().stream().map(Book::title).toList());

        assertEquals(0, catalog.search("100%", PageRequest.of(1, 10, "title")).totalItems());
    }

    @Test
    void savesFindsAndDeletesComments() {
        Instant now = Instant.parse("2026-12-06T12:00:00Z");
        Comment saved = comments.save(3, "Іван", "Тест", now);
        assertTrue(saved.id() > 0);
        assertEquals(now, comments.findById(saved.id()).orElseThrow().createdAt());
        assertEquals(saved.id(), comments.findByBookId(3).get(0).id());

        assertTrue(comments.deleteById(saved.id()));
        assertFalse(comments.deleteById(saved.id()));
        assertTrue(comments.findById(saved.id()).isEmpty());
    }

    @Test
    void savesBook() {
        Book saved = catalog.save("Енеїда", "Іван Котляревський", 1798, null);
        assertTrue(saved.id() > 0);
        assertEquals(saved, catalog.findById(saved.id()).orElseThrow());
        assertEquals(16, catalog.search(null, PageRequest.of(1, 10, "title")).totalItems());
    }
}
