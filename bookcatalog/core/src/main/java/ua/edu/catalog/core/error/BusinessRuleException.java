package ua.edu.catalog.core.error;

/** Порушено бізнес-правило, дія конфліктує зі станом даних (web-рівень перетворює на 409). */
public class BusinessRuleException extends DomainException {
    public BusinessRuleException(String message) {
        super(message);
    }
}
