package ua.edu.catalog.web.dto;

import ua.edu.catalog.core.model.Book;

import java.util.List;

/** GET /books/{id}: книга разом з відгуками. */
public record BookDetails(Book book, List<CommentView> comments, long deleteWindowHours) {
}
