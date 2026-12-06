package ua.edu.catalog.core.port;

/** Технічний збій сховища (БД недоступна, помилка SQL тощо). Web-рівень перетворює на 500. */
public class RepositoryException extends RuntimeException {
    public RepositoryException(String message, Throwable cause) {
        super(message, cause);
    }
}
