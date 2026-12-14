package ua.edu.catalog.core.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ua.edu.catalog.core.error.BusinessRuleException;
import ua.edu.catalog.core.error.NotFoundException;
import ua.edu.catalog.core.error.ValidationException;
import ua.edu.catalog.core.model.Book;
import ua.edu.catalog.core.model.Comment;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommentServiceTest {

    private static final Instant NOW = Instant.parse("2026-12-06T12:00:00Z");

    private InMemoryPorts.Comments comments;
    private CatalogService catalog;

    @BeforeEach
    void setUp() {
        comments = new InMemoryPorts.Comments();
        catalog = new CatalogService(new InMemoryPorts.Catalog()
                .with(new Book(1, "Кобзар", "Тарас Шевченко", 1840, "")));
    }

    private CommentService serviceAt(Instant now) {
        return new CommentService(comments, catalog, Clock.fixed(now, ZoneOffset.UTC));
    }

    @Test
    void addsValidCommentWithCurrentTime() {
        Comment c = serviceAt(NOW).addComment(1, "  Іван ", " Чудова книга ");
        assertEquals("Іван", c.author());
        assertEquals("Чудова книга", c.text());
        assertEquals(NOW, c.createdAt());
    }

    @Test
    void rejectsInvalidFields() {
        CommentService service = serviceAt(NOW);
        assertThrows(ValidationException.class, () -> service.addComment(1, " ", "text"));
        assertThrows(ValidationException.class, () -> service.addComment(1, "a".repeat(65), "text"));
        assertThrows(ValidationException.class, () -> service.addComment(1, "Іван", ""));
        assertThrows(ValidationException.class, () -> service.addComment(1, "Іван", "t".repeat(1001)));
    }

    @Test
    void commentForUnknownBookIsNotFound() {
        assertThrows(NotFoundException.class, () -> serviceAt(NOW).addComment(42, "Іван", "text"));
    }

    @Test
    void deletesCommentWithin24Hours() {
        Comment c = serviceAt(NOW).addComment(1, "Іван", "text");
        CommentService later = serviceAt(NOW.plus(Duration.ofHours(23)));
        later.deleteComment(1, c.id());
        assertTrue(comments.data.isEmpty());
    }

    @Test
    void deletesCommentExactlyAt24Hours() {
        Comment c = serviceAt(NOW).addComment(1, "Іван", "text");
        serviceAt(NOW.plus(Duration.ofHours(24))).deleteComment(1, c.id());
        assertTrue(comments.data.isEmpty());
    }

    @Test
    void refusesToDeleteCommentOlderThan24Hours() {
        Comment c = serviceAt(NOW).addComment(1, "Іван", "text");
        CommentService later = serviceAt(NOW.plus(Duration.ofHours(24)).plusSeconds(1));
        assertFalse(later.canDelete(c));
        assertThrows(BusinessRuleException.class, () -> later.deleteComment(1, c.id()));
        assertEquals(1, comments.data.size());
    }

    @Test
    void commentOfAnotherBookIsNotFound() {
        catalog = new CatalogService(new InMemoryPorts.Catalog()
                .with(new Book(1, "A", "A", 2000, ""))
                .with(new Book(2, "B", "B", 2000, "")));
        Comment c = serviceAt(NOW).addComment(1, "Іван", "text");
        assertThrows(NotFoundException.class, () -> serviceAt(NOW).deleteComment(2, c.id()));
    }

    @Test
    void rejectsInvalidIds() {
        CommentService service = serviceAt(NOW);
        assertThrows(ValidationException.class, () -> service.addComment(0, "Іван", "text"));
        assertThrows(ValidationException.class, () -> service.deleteComment(1, 0));
        assertThrows(ValidationException.class, () -> service.deleteComment(-1, 5));
    }

    @Test
    void modelsRequireMandatoryFields() {
        assertThrows(NullPointerException.class, () -> new Book(1, null, "A", 2000, ""));
        assertThrows(NullPointerException.class, () -> new Comment(1, 1, "A", "text", null));
    }
}
