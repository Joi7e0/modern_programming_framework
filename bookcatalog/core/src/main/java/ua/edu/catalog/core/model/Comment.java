package ua.edu.catalog.core.model;

import java.time.Instant;
import java.util.Objects;

/** Відгук до книги. createdAt потрібен для правила «видалення лише протягом 24 годин». */
public record Comment(long id, long bookId, String author, String text, Instant createdAt) {

    public Comment {
        Objects.requireNonNull(author, "author");
        Objects.requireNonNull(text, "text");
        Objects.requireNonNull(createdAt, "createdAt");
    }
}
