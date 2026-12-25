package ua.edu.catalog.core.model;

import java.util.Objects;

/** Книга з каталогу. Назва і автор обов'язкові (перевірка під час створення об'єкта). */
public record Book(long id, String title, String author, int year, String description) {

    public Book {
        Objects.requireNonNull(title, "title");
        Objects.requireNonNull(author, "author");
    }
}
