package ua.edu.traveler.service.error;

/** Дія порушує правило предметної області. */
public class BusinessRuleException extends RuntimeException {
    public BusinessRuleException(String message) {
        super(message);
    }
}
