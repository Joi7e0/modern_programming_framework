package ua.edu.catalog.boot.service;

import java.time.Instant;

/** Відгук для JSON-відповіді: поле deletable показує, чи ще можна його видалити. */
public record CommentView(long id, long bookId, String author, String text, Instant createdAt, boolean deletable) {
}
