package ua.edu.traveler.service.error;

/** Запису немає або його не можна показувати цьому користувачу. */
public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}
