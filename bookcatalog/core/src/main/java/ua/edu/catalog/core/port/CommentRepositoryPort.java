package ua.edu.catalog.core.port;

import ua.edu.catalog.core.model.Comment;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/** Вихідний порт для відгуків. Реалізація — у модулі persistence. */
public interface CommentRepositoryPort {

    /** Відгуки книги, найновіші першими. */
    List<Comment> findByBookId(long bookId);

    Optional<Comment> findById(long id);

    Comment save(long bookId, String author, String text, Instant createdAt);

    boolean deleteById(long id);
}
