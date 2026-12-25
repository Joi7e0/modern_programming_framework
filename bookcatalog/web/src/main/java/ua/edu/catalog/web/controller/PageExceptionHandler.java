package ua.edu.catalog.web.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ua.edu.catalog.core.error.NotFoundException;
import ua.edu.catalog.core.error.ValidationException;

/**
 * Помилки HTML-сторінок. Лаба 10: замість JSON або сторінки Tomcat - редирект на /problem,
 * а статус і повідомлення передаються flash-атрибутами (живуть рівно один наступний запит).
 */
@ControllerAdvice(assignableTypes = {BooksController.class, UsersController.class})
public class PageExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(PageExceptionHandler.class);

    @ExceptionHandler({ValidationException.class, MethodArgumentTypeMismatchException.class})
    public String badRequest(Exception e, HttpServletRequest req, RedirectAttributes ra) {
        return toProblemPage(HttpStatus.BAD_REQUEST, e, req, ra);
    }

    @ExceptionHandler(NotFoundException.class)
    public String notFound(NotFoundException e, HttpServletRequest req, RedirectAttributes ra) {
        return toProblemPage(HttpStatus.NOT_FOUND, e, req, ra);
    }

    private String toProblemPage(HttpStatus status, Exception e, HttpServletRequest req, RedirectAttributes ra) {
        String message = e instanceof MethodArgumentTypeMismatchException m
                ? "Неправильне значення параметра " + m.getName() + ": " + m.getValue()
                : e.getMessage();
        log.warn("{} {} -> {} {} (redirect to /problem)", req.getMethod(), req.getRequestURI(), status.value(),
                message);
        ra.addFlashAttribute("status", status.value());
        ra.addFlashAttribute("error", status.getReasonPhrase());
        ra.addFlashAttribute("message", message);
        ra.addFlashAttribute("path", req.getRequestURI());
        return "redirect:/problem";
    }
}
