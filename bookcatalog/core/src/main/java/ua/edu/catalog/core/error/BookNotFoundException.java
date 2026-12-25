package ua.edu.catalog.core.error;

/** Лаба 10: книгу з таким id не знайдено. Web-рівень перетворює на 404. */
public class BookNotFoundException extends NotFoundException {
    public BookNotFoundException(long bookId) {
        super("Книгу з id=" + bookId + " не знайдено");
    }
}
