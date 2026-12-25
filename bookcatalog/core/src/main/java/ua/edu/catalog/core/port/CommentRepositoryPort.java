package ua.edu.catalog.core.port;

import ua.edu.catalog.core.model.Comment;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/** Вихідний порт для відгуків. Реалізація - у модулі persistence (JPA). */
public interface CommentRepositoryPort {

    /** Відгуки книги, найновіші першими. */
    List<Comment> findByBookId(long bookId);

    /** Відгуки користувача, найновіші першими. */
    List<Comment> findByUserId(long userId);

    Optional<Comment> findById(long id);

    Comment save(long bookId, long userId, String text, Instant createdAt);

    /** Лаба 10: видаляє відгук, лише якщо він належить цій книзі. false - такого відгуку в книзі немає. */
    boolean delete(long bookId, long commentId);
}
