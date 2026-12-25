package ua.edu.catalog.core.error;

/**
 * Лаба 10: невалідні дані для видалення відгуку - id не додатні, немає createdAt,
 * або createdAt не збігається з датою відгуку в БД. Web-рівень перетворює на 400.
 */
public class InvalidCommentDeleteException extends ValidationException {
    public InvalidCommentDeleteException(String message) {
        super(message);
    }
}
