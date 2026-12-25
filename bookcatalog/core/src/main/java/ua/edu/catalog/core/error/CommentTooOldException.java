package ua.edu.catalog.core.error;

/** Лаба 10: відгук старший за 24 години, видаляти його вже не можна. Web-рівень перетворює на 400. */
public class CommentTooOldException extends BusinessRuleException {

    public static final String MESSAGE = "Коментар створено більше ніж 24 години тому і не може бути видалений";

    public CommentTooOldException() {
        super(MESSAGE);
    }
}
