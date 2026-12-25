package ua.edu.catalog.core.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ua.edu.catalog.core.error.CommentTooOldException;
import ua.edu.catalog.core.error.NotFoundException;
import ua.edu.catalog.core.error.ValidationException;
import ua.edu.catalog.core.model.Book;
import ua.edu.catalog.core.model.Comment;
import ua.edu.catalog.core.model.User;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Сценарії відгуків на портах у пам'яті (з лаб 2-9); тести delete(...) з Mockito - у CommentServiceTest. */
class CommentServiceInMemoryTest {

    private static final Instant NOW = Instant.parse("2026-12-06T12:00:00Z");

    private InMemoryPorts.Catalog books;
    private InMemoryPorts.Users userData;
    private InMemoryPorts.Comments comments;
    private CatalogService catalog;
    private UserService users;

    @BeforeEach
    void setUp() {
        books = new InMemoryPorts.Catalog()
                .with(new Book(1, "Кобзар", "Тарас Шевченко", 1840, ""))
                .with(new Book(2, "Енеїда", "Іван Котляревський", 1798, ""));
        userData = new InMemoryPorts.Users()
                .with(new User(1, "olena", "USER"))
                .with(new User(2, "maksym", "ADMIN"));
        comments = new InMemoryPorts.Comments(books, userData);
        catalog = new CatalogService(books);
        users = new UserService(userData, raw -> "hash:" + raw);
    }

    private CommentService serviceAt(Instant now) {
        return new CommentService(comments, catalog, users, Clock.fixed(now, ZoneOffset.UTC));
    }

    @Test
    void addsValidCommentOfUserWithCurrentTime() {
        Comment c = serviceAt(NOW).addComment(1, 1, " Чудова книга ");
        assertEquals("olena", c.author());
        assertEquals(1, c.userId());
        assertEquals("Кобзар", c.bookTitle());
        assertEquals("Чудова книга", c.text());
        assertEquals(NOW, c.createdAt());
    }

    @Test
    void rejectsInvalidText() {
        CommentService service = serviceAt(NOW);
        assertThrows(ValidationException.class, () -> service.addComment(1, 1, " "));
        assertThrows(ValidationException.class, () -> service.addComment(1, 1, null));
        assertThrows(ValidationException.class, () -> service.addComment(1, 1, "t".repeat(1001)));
    }

    @Test
    void unknownBookOrUserIsNotFound() {
        assertThrows(NotFoundException.class, () -> serviceAt(NOW).addComment(42, 1, "text"));
        assertThrows(NotFoundException.class, () -> serviceAt(NOW).addComment(1, 42, "text"));
        assertThrows(NotFoundException.class, () -> serviceAt(NOW).getCommentsByUser(42));
    }

    @Test
    void commentsOfUserAreNewestFirst() {
        serviceAt(NOW).addComment(1, 1, "перший");
        serviceAt(NOW.plusSeconds(60)).addComment(2, 1, "другий");
        serviceAt(NOW.plusSeconds(120)).addComment(1, 2, "чужий");

        var list = serviceAt(NOW).getCommentsByUser(1);
        assertEquals(2, list.size());
        assertEquals("другий", list.get(0).text());
        assertEquals("Енеїда", list.get(0).bookTitle());
        assertEquals("перший", list.get(1).text());
    }

    @Test
    void deletesCommentWithin24Hours() {
        Comment c = serviceAt(NOW).addComment(1, 1, "text");
        serviceAt(NOW.plus(Duration.ofHours(23))).deleteComment(1, c.id());
        assertTrue(comments.data.isEmpty());
    }

    @Test
    void deletesCommentExactlyAt24Hours() {
        Comment c = serviceAt(NOW).addComment(1, 1, "text");
        serviceAt(NOW.plus(Duration.ofHours(24))).deleteComment(1, c.id());
        assertTrue(comments.data.isEmpty());
    }

    @Test
    void refusesToDeleteCommentOlderThan24Hours() {
        Comment c = serviceAt(NOW).addComment(1, 1, "text");
        CommentService later = serviceAt(NOW.plus(Duration.ofHours(24)).plusSeconds(1));
        assertFalse(later.canDelete(c));
        assertThrows(CommentTooOldException.class, () -> later.deleteComment(1, c.id()));
        assertEquals(1, comments.data.size());
    }

    @Test
    void commentOfAnotherBookIsNotFound() {
        Comment c = serviceAt(NOW).addComment(1, 1, "text");
        assertThrows(NotFoundException.class, () -> serviceAt(NOW).deleteComment(2, c.id()));
    }

    @Test
    void rejectsInvalidIds() {
        CommentService service = serviceAt(NOW);
        assertThrows(ValidationException.class, () -> service.addComment(0, 1, "text"));
        assertThrows(ValidationException.class, () -> service.addComment(1, 0, "text"));
        assertThrows(ValidationException.class, () -> service.deleteComment(1, 0));
        assertThrows(ValidationException.class, () -> service.deleteComment(-1, 5));
    }

    @Test
    void modelsRequireMandatoryFields() {
        assertThrows(NullPointerException.class, () -> new Book(1, null, "A", 2000, ""));
        assertThrows(NullPointerException.class, () -> new Comment(1, 1, "B", 1, "A", "text", null));
        assertThrows(NullPointerException.class, () -> new User(1, null, "USER"));
    }
}
