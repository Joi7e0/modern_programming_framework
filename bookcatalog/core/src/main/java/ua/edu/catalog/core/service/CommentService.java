package ua.edu.catalog.core.service;

import ua.edu.catalog.core.error.BusinessRuleException;
import ua.edu.catalog.core.error.NotFoundException;
import ua.edu.catalog.core.error.ValidationException;
import ua.edu.catalog.core.model.Comment;
import ua.edu.catalog.core.port.CommentRepositoryPort;

import jakarta.annotation.security.RolesAllowed;
import jakarta.transaction.Transactional;

import java.time.Clock;
import java.time.Duration;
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
     * Видаляє відгук, якщо з моменту створення минуло не більше 24 годин.
     * @return видалений відгук (для логування на верхньому рівні)
     * @throws NotFoundException      книги/відгуку немає або відгук належить іншій книзі
     * @throws BusinessRuleException  вікно у 24 години минуло
     */
    @Transactional
    @RolesAllowed(UserService.ROLE_ADMIN)
    public Comment deleteComment(long bookId, long commentId) {
        if (commentId <= 0) {
            throw new ValidationException("comment id must be a positive number");
        }
        catalog.getBook(bookId);
        Comment comment = comments.findById(commentId)
                .filter(c -> c.bookId() == bookId)
                .orElseThrow(() -> new NotFoundException(
                        "Comment " + commentId + " not found for book " + bookId));

        if (!canDelete(comment)) {
            throw new BusinessRuleException("Comment " + commentId
                    + " is older than 24 hours and can no longer be deleted");
        }
        if (!comments.deleteById(commentId)) {
            throw new NotFoundException("Comment " + commentId + " not found for book " + bookId);
        }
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
