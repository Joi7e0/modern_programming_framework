package ua.edu.catalog.core.error;

/** Об'єкт не знайдено (web-рівень перетворює на 404). */
public class NotFoundException extends DomainException {
    public NotFoundException(String message) {
        super(message);
    }
}
