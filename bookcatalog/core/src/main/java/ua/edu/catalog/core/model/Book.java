package ua.edu.catalog.core.model;

/** Книга з каталогу. */
public record Book(long id, String title, String author, int year, String description) {
}
