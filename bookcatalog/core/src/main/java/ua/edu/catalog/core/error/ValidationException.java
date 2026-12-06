package ua.edu.catalog.core.error;

/** Некоректні вхідні дані (web-рівень перетворює на 400). */
public class ValidationException extends DomainException {
    public ValidationException(String message) {
        super(message);
    }
}
