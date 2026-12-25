package ua.edu.catalog.persistence;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import ua.edu.catalog.core.model.Book;
import ua.edu.catalog.core.model.Comment;
import ua.edu.catalog.core.page.Page;
import ua.edu.catalog.core.page.PageRequest;
import ua.edu.catalog.persistence.adapter.CatalogJpaAdapter;
import ua.edu.catalog.persistence.adapter.CommentJpaAdapter;
import ua.edu.catalog.persistence.adapter.UserJpaAdapter;
import ua.edu.catalog.persistence.config.PersistenceConfig;
import ua.edu.catalog.persistence.repository.BookRepository;
import ua.edu.catalog.persistence.repository.CommentRepository;
import ua.edu.catalog.persistence.repository.UserRepository;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Лаба 8: репозиторії Spring Data і адаптери портів на H2 у пам'яті.
 * Схему і тестові дані створюють міграції Flyway (V1__init.sql, V2__test_data.sql).
 * Кожен тест виконується в транзакції, яка наприкінці відкочується.
 */
@DataJpaTest
@Import(PersistenceConfig.class)
class JpaPersistenceTest {

    @Autowired
    private BookRepository bookRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private CommentRepository commentRepository;
    @Autowired
    private CatalogJpaAdapter catalog;
    @Autowired
    private CommentJpaAdapter comments;
    @Autowired
    private UserJpaAdapter users;

    @Test
    void flywayCreatesSchemaAndTestData() {
        assertEquals(15, bookRepository.count());
        assertEquals(4, userRepository.count());
        assertEquals(8, commentRepository.count());
    }

    @Test
    void searchIsCaseInsensitiveSortedAndPaged() {
        Page<Book> page = catalog.search("БАГРЯНИЙ", PageRequest.of(1, 5, "year,desc"));
        assertEquals(2, page.totalItems());
        assertEquals("Сад Гетсиманський", page.items().get(0).title());

        Page<Book> all = catalog.search(null, PageRequest.of(2, 5, "title"));
        assertEquals(15, all.totalItems());
        assertEquals(3, all.totalPages());
        assertEquals(5, all.items().size());
    }

    @Test
    void savesAndFindsBook() {
        Book saved = catalog.save("Мартин Боруля", "Іван Карпенко-Карий", 1886, null);
        assertTrue(saved.id() > 0);
        assertEquals("Мартин Боруля", catalog.findById(saved.id()).orElseThrow().title());
    }

    @Test
    void commentsOfUserHaveBookTitleNewestFirst() {
        long olena = userRepository.findAll().stream()
                .filter(u -> u.getUsername().equals("olena")).findFirst().orElseThrow().getId();
        long book = bookRepository.findAll().stream()
                .filter(b -> b.getTitle().equals("Енеїда")).findFirst().orElseThrow().getId();

        Comment added = comments.save(book, olena, "Новий відгук", Instant.now());
        List<Comment> list = comments.findByUserId(olena);

        assertEquals(4, list.size());
        assertEquals(added.id(), list.get(0).id());
        assertEquals("Енеїда", list.get(0).bookTitle());
        assertEquals("olena", list.get(0).author());
        assertEquals(4, commentRepository.findByUserId(olena).size());
    }

    @Test
    void deletingBookDeletesItsCommentsByCascade() {
        long cleanCode = bookRepository.findAll().stream()
                .filter(b -> b.getTitle().equals("Clean Code")).findFirst().orElseThrow().getId();
        assertEquals(3, comments.findByBookId(cleanCode).size());

        assertTrue(catalog.deleteById(cleanCode));

        assertFalse(catalog.findById(cleanCode).isPresent());
        assertEquals(5, commentRepository.count());
        assertFalse(catalog.deleteById(cleanCode));
    }

    @Test
    void accountHasPlainBcryptHashAfterV3AndNewUserIsSaved() {
        var account = users.findAccountByUsername("maksym").orElseThrow();
        assertEquals("ADMIN", account.role());
        assertTrue(account.passwordHash().startsWith("$2a$10$"));

        assertFalse(users.existsByUsername("newbie"));
        var saved = users.save("newbie", "$2a$10$hash", "USER");
        assertTrue(saved.id() > 0);
        assertTrue(users.existsByUsername("newbie"));
    }

    @Test
    void commentIsDeletedOnlyFromItsBook() {
        long cleanCode = bookRepository.findAll().stream()
                .filter(b -> b.getTitle().equals("Clean Code")).findFirst().orElseThrow().getId();
        Comment c = comments.findByBookId(cleanCode).get(0);

        assertFalse(comments.delete(cleanCode + 1, c.id()));
        assertTrue(comments.findById(c.id()).isPresent());
        assertTrue(comments.delete(cleanCode, c.id()));
        assertFalse(comments.findById(c.id()).isPresent());
    }

    @Test
    void usersAreSortedByUsername() {
        assertEquals(List.of("andriy", "iryna", "maksym", "olena"),
                users.findAll().stream().map(u -> u.username()).toList());
    }
}
