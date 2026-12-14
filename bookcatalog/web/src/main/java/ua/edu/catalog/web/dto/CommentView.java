package ua.edu.catalog.web.dto;

import ua.edu.catalog.core.model.Comment;

import java.time.Instant;

/** Відгук у JSON-відповіді; deletable - чи ще можна його видалити (24 години). */
public record CommentView(long id, long bookId, String author, String text, Instant createdAt, boolean deletable) {

    public static CommentView of(Comment c, boolean deletable) {
        return new CommentView(c.id(), c.bookId(), c.author(), c.text(), c.createdAt(), deletable);
    }
}
