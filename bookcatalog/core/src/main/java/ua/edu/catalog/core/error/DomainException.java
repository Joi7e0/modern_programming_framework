package ua.edu.catalog.core.error;

/** Базовий виняток доменного шару. Не знає нічого про HTTP-коди. */
public class DomainException extends RuntimeException {
    public DomainException(String message) {
        super(message);
    }
}
