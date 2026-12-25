package ua.edu.catalog.core.service;

import org.junit.jupiter.api.Test;
import ua.edu.catalog.core.error.BookNotFoundException;
import ua.edu.catalog.core.error.CommentTooOldException;
import ua.edu.catalog.core.error.InvalidCommentDeleteException;
import ua.edu.catalog.core.error.NotFoundException;
import ua.edu.catalog.core.model.Comment;
import ua.edu.catalog.core.port.CommentRepositoryPort;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Лаба 10: юніт-тести CommentService.delete(bookId, commentId, createdAt) з Mockito.
 * Порт репозиторію - мок: перевіряємо, що при помилках він не викликається, а при успіху - викликається delete.
 */
class CommentServiceTest {

    private static final Instant NOW = Instant.parse("2026-12-25T12:00:00Z");

    private final CommentRepositoryPort repo = mock(CommentRepositoryPort.class);
    private final CatalogService catalog = mock(CatalogService.class);
    private final UserService users = mock(UserService.class);
    private final CommentService service =
            new CommentService(repo, catalog, users, Clock.fixed(NOW, ZoneOffset.UTC));

    private static Comment comment(long id, long bookId, Instant createdAt) {
        return new Comment(id, bookId, "Кобзар", 1, "olena", "текст", createdAt);
    }

    @Test
    void invalidIdsThrowAndRepositoryIsNotCalled() {
        assertThrows(InvalidCommentDeleteException.class, () -> service.delete(0, 2, NOW));
        assertThrows(InvalidCommentDeleteException.class, () -> service.delete(1, 0, NOW));
        assertThrows(InvalidCommentDeleteException.class, () -> service.delete(-1, -5, NOW));
        verifyNoInteractions(repo);
    }

    @Test
    void missingCreatedAtThrows() {
        assertThrows(InvalidCommentDeleteException.class, () -> service.delete(1, 2, null));
        verifyNoInteractions(repo);
    }

    @Test
    void commentOlderThan24HoursThrows() {
        Instant old = NOW.minus(Duration.ofHours(24)).minusSeconds(1);
        CommentTooOldException e = assertThrows(CommentTooOldException.class, () -> service.delete(1, 2, old));
        assertEquals("Коментар створено більше ніж 24 години тому і не може бути видалений", e.getMessage());
        verifyNoInteractions(repo);
    }

    @Test
    void validDataCallsRepositoryDelete() {
        Instant created = NOW.minus(Duration.ofHours(1));
        when(repo.findById(2L)).thenReturn(Optional.of(comment(2, 1, created)));
        when(repo.delete(1L, 2L)).thenReturn(true);

        service.delete(1L, 2L, created);

        verify(repo).delete(1L, 2L);
    }

    @Test
    void exactly24HoursIsStillAllowed() {
        Instant created = NOW.minus(Duration.ofHours(24));
        when(repo.findById(2L)).thenReturn(Optional.of(comment(2, 1, created)));
        when(repo.delete(1L, 2L)).thenReturn(true);

        service.delete(1L, 2L, created);

        verify(repo).delete(1L, 2L);
    }

    // --- додаткові тести (розширення) ---

    @Test
    void createdAtMustMatchDatabase() {
        // клієнт підробив дату, щоб видалити старий відгук
        when(repo.findById(2L)).thenReturn(Optional.of(comment(2, 1, NOW.minus(Duration.ofDays(3)))));

        assertThrows(InvalidCommentDeleteException.class, () -> service.delete(1, 2, NOW.minusSeconds(60)));
        verify(repo, never()).delete(anyLong(), anyLong());
    }

    @Test
    void unknownBookThrowsBookNotFound() {
        when(catalog.getBook(9)).thenThrow(new BookNotFoundException(9));

        assertThrows(BookNotFoundException.class, () -> service.delete(9, 2, NOW));
        verifyNoInteractions(repo);
    }

    @Test
    void commentOfAnotherBookIsNotFound() {
        when(repo.findById(2L)).thenReturn(Optional.of(comment(2, 5, NOW)));

        assertThrows(NotFoundException.class, () -> service.delete(1, 2, NOW));
        verify(repo, never()).delete(anyLong(), anyLong());
    }
}
