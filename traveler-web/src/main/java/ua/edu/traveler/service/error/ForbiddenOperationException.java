package ua.edu.traveler.service.error;

/** Запис видно, але змінювати його користувач не має права. */
public class ForbiddenOperationException extends RuntimeException {
    public ForbiddenOperationException(String message) {
        super(message);
    }
}
