package ua.edu.catalog.core.model;

import java.time.Instant;
import java.util.Objects;

/**
 * Відгук до книги від користувача.
 * Лаба 8: відгук пише користувач (userId), author - його username; bookTitle - для сторінки відгуків користувача.
 * createdAt потрібен для правила «видалення лише протягом 24 годин».
 */
public record Comment(long id, long bookId, String bookTitle, long userId, String author, String text,
                      Instant createdAt) {
    public Comment {
        Objects.requireNonNull(bookTitle, "bookTitle");
        Objects.requireNonNull(author, "author");
        Objects.requireNonNull(text, "text");
        Objects.requireNonNull(createdAt, "createdAt");
    }
}
