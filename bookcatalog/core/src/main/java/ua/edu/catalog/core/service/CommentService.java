package ua.edu.catalog.core.service;

import ua.edu.catalog.core.error.BookNotFoundException;
import ua.edu.catalog.core.error.CommentTooOldException;
import ua.edu.catalog.core.error.InvalidCommentDeleteException;
import ua.edu.catalog.core.error.NotFoundException;
import ua.edu.catalog.core.error.ValidationException;
import ua.edu.catalog.core.model.Comment;
import ua.edu.catalog.core.port.CommentRepositoryPort;

import jakarta.annotation.security.RolesAllowed;
import jakarta.transaction.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;

/**
 * Сценарії роботи з відгуками та їхні бізнес-правила:
 * валідація тексту, автор - наявний користувач, видалення лише протягом 24 годин після створення.
 * Лаба 9: писати відгуки можуть USER і ADMIN, видаляти - лише ADMIN (RolesAllowed).
 */
public class CommentService {

    public static final int TEXT_MAX = 1000;
    public static final Duration DELETE_WINDOW = Duration.ofHours(24);

    private final CommentRepositoryPort comments;
    private final CatalogService catalog;
    private final UserService users;
    private final Clock clock;

    public CommentService(CommentRepositoryPort comments, CatalogService catalog, UserService users, Clock clock) {
        this.comments = Objects.requireNonNull(comments, "comments");
        this.catalog = Objects.requireNonNull(catalog, "catalog");
        this.users = Objects.requireNonNull(users, "users");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /** Відгуки книги, найновіші першими. */
    public List<Comment> listComments(long bookId) {
        catalog.getBook(bookId); // 404, якщо книги немає
        return comments.findByBookId(bookId);
    }

    /** Відгуки користувача, найновіші першими (сторінка /users/{id}/comments). */
    public List<Comment> getCommentsByUser(long userId) {
        users.findById(userId); // 404, якщо користувача немає
        return comments.findByUserId(userId);
    }

    @Transactional
    @RolesAllowed({UserService.ROLE_USER, UserService.ROLE_ADMIN})
    public Comment addComment(long bookId, long userId, String text) {
        catalog.getBook(bookId);
        users.findById(userId);
        String t = text == null ? "" : text.strip();
        validate(t);
        return comments.save(bookId, userId, t, clock.instant().truncatedTo(ChronoUnit.MILLIS));
    }

    /**
     * Лаба 10: видалення відгуку з валідацією і власними винятками.
     * Порт репозиторію викликається лише після успішних перевірок.
     *
     * @param createdAt дата створення відгуку з запиту; має збігатися з датою в БД (захист від підробки)
     * @throws InvalidCommentDeleteException id не додатні, немає createdAt або createdAt не збігається з БД
     * @throws CommentTooOldException        відгук старший за 24 години
     * @throws BookNotFoundException         книги немає
     * @throws NotFoundException             відгуку немає в цій книзі
     */
    @Transactional
    @RolesAllowed(UserService.ROLE_ADMIN)
    public void delete(long bookId, long commentId, Instant createdAt) {
        if (bookId <= 0 || commentId <= 0) {
            throw new InvalidCommentDeleteException("bookId і commentId мають бути додатними числами");
        }
        if (createdAt == null) {
            throw new InvalidCommentDeleteException("Не вказано дату створення коментаря (createdAt)");
        }
        if (Duration.between(createdAt, clock.instant()).compareTo(DELETE_WINDOW) > 0) {
            throw new CommentTooOldException();
        }
        catalog.getBook(bookId); // BookNotFoundException
        Comment stored = comments.findById(commentId)
                .filter(c -> c.bookId() == bookId)
                .orElseThrow(() -> new NotFoundException(
                        "Коментар " + commentId + " не знайдено в книзі " + bookId));
        // порівнюємо з точністю до мілісекунд - так дата зберігається в БД
        if (!stored.createdAt().truncatedTo(ChronoUnit.MILLIS).equals(createdAt.truncatedTo(ChronoUnit.MILLIS))) {
            throw new InvalidCommentDeleteException("createdAt не збігається з датою створення коментаря");
        }
        if (!comments.delete(bookId, commentId)) {
            throw new NotFoundException("Коментар " + commentId + " не знайдено в книзі " + bookId);
        }
    }

    /**
     * Видалення через JSON API (DELETE /api/books/{id}/comments/{commentId}): дата береться з БД,
     * далі ті самі перевірки, що й у {@link #delete(long, long, Instant)}.
     * @return видалений відгук (для логування на верхньому рівні)
     */
    @Transactional
    @RolesAllowed(UserService.ROLE_ADMIN)
    public Comment deleteComment(long bookId, long commentId) {
        if (bookId <= 0 || commentId <= 0) {
            throw new InvalidCommentDeleteException("bookId і commentId мають бути додатними числами");
        }
        catalog.getBook(bookId);
        Comment comment = comments.findById(commentId)
                .filter(c -> c.bookId() == bookId)
                .orElseThrow(() -> new NotFoundException(
                        "Коментар " + commentId + " не знайдено в книзі " + bookId));
        delete(bookId, commentId, comment.createdAt());
        return comment;
    }

    /** true, якщо вік відгуку не перевищує 24 годин. */
    public boolean canDelete(Comment comment) {
        return age(comment).compareTo(DELETE_WINDOW) <= 0;
    }

    public Duration age(Comment comment) {
        return Duration.between(comment.createdAt(), clock.instant());
    }

    static void validate(String text) {
        if (text.isEmpty()) {
            throw new ValidationException("text is required");
        }
        if (text.length() > TEXT_MAX) {
            throw new ValidationException("text must be at most " + TEXT_MAX + " characters");
        }
    }
}
