package ua.edu.catalog.web.http;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import ua.edu.catalog.core.error.BookNotFoundException;
import ua.edu.catalog.core.error.BusinessRuleException;
import ua.edu.catalog.core.error.CommentTooOldException;
import ua.edu.catalog.core.error.InvalidCommentDeleteException;
import ua.edu.catalog.core.error.NotFoundException;
import ua.edu.catalog.core.error.ValidationException;

/**
 * Лаба 10: глобальна обробка помилок JSON API (усі контролери пакета controller.api: /api/... і /comments/...).
 * Виняток -> HTTP-статус + JSON {"error": "...", "status": ..., "path": ..., "timestamp": ...} + запис у лог.
 * Spring шукає найточніший обробник, тому CommentTooOldException потрапляє у свій метод (400),
 * а не в загальний BusinessRuleException (409). Помилки HTML-сторінок обробляє PageExceptionHandler.
 */
@RestControllerAdvice(basePackages = "ua.edu.catalog.web.controller.api")
public class GlobalApiExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalApiExceptionHandler.class);

    // --- винятки видалення коментаря (лаба 10) ---

    @ExceptionHandler(InvalidCommentDeleteException.class)
    public ResponseEntity<ApiError> invalidDelete(InvalidCommentDeleteException e, HttpServletRequest req) {
        return error(400, e.getMessage(), req, null);
    }

    @ExceptionHandler(CommentTooOldException.class)
    public ResponseEntity<ApiError> tooOld(CommentTooOldException e, HttpServletRequest req) {
        return error(400, e.getMessage(), req, null);
    }

    @ExceptionHandler(BookNotFoundException.class)
    public ResponseEntity<ApiError> bookNotFound(BookNotFoundException e, HttpServletRequest req) {
        return error(404, e.getMessage(), req, null);
    }

    // --- загальні винятки core (з попередніх лаб) ---

    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ApiError> validation(ValidationException e, HttpServletRequest req) {
        return error(400, e.getMessage(), req, null);
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ApiError> notFound(NotFoundException e, HttpServletRequest req) {
        return error(404, e.getMessage(), req, null);
    }

    @ExceptionHandler(BusinessRuleException.class)
    public ResponseEntity<ApiError> conflict(BusinessRuleException e, HttpServletRequest req) {
        return error(409, e.getMessage(), req, null);
    }

    // --- помилки Spring MVC і Security ---

    /** /api/books/abc або createdAt=abc: параметр не того типу. */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiError> typeMismatch(MethodArgumentTypeMismatchException e, HttpServletRequest req) {
        String type = e.getRequiredType() == null ? "a valid value" : "a " + e.getRequiredType().getSimpleName();
        return error(400, e.getName() + " must be " + type, req, null);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> unreadable(HttpMessageNotReadableException e, HttpServletRequest req) {
        return error(400, "Malformed JSON body", req, null);
    }

    /** @RolesAllowed у сервісі відмовив (USER замість ADMIN) -> 403, а не 500. */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiError> forbidden(AccessDeniedException e, HttpServletRequest req) {
        return error(403, "Access denied", req, null);
    }

    /** Решта: помилки Spring MVC (404, 405, 415) мають свій код, інше - 500. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> other(Exception e, HttpServletRequest req) {
        if (e instanceof ErrorResponse er) {
            String detail = er.getBody().getDetail();
            return error(er.getStatusCode().value(), detail == null ? e.getMessage() : detail, req, null);
        }
        return error(500, "Internal server error", req, e);
    }

    private ResponseEntity<ApiError> error(int status, String message, HttpServletRequest req, Exception cause) {
        String path = req.getRequestURI();
        if (status >= 500) {
            log.error("{} {} -> {}", req.getMethod(), path, status, cause);
        } else {
            log.warn("{} {} -> {} {}", req.getMethod(), path, status, message);
        }
        return ResponseEntity.status(status)
                .contentType(MediaType.APPLICATION_JSON)
                .body(ApiError.of(status, message, path));
    }
}
