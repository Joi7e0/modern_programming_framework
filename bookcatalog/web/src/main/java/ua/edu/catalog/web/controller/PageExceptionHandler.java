package ua.edu.catalog.web.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.ModelAndView;
import ua.edu.catalog.core.error.NotFoundException;
import ua.edu.catalog.core.error.ValidationException;

/** Помилки HTML-сторінок: замість JSON показуємо шаблон templates/error.html. */
@ControllerAdvice(assignableTypes = {BooksController.class, UsersController.class})
public class PageExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(PageExceptionHandler.class);

    @ExceptionHandler({ValidationException.class, MethodArgumentTypeMismatchException.class})
    public ModelAndView badRequest(Exception e, HttpServletRequest req) {
        return page(HttpStatus.BAD_REQUEST, e, req);
    }

    @ExceptionHandler(NotFoundException.class)
    public ModelAndView notFound(NotFoundException e, HttpServletRequest req) {
        return page(HttpStatus.NOT_FOUND, e, req);
    }

    private ModelAndView page(HttpStatus status, Exception e, HttpServletRequest req) {
        log.warn("{} {} -> {} {}", req.getMethod(), req.getRequestURI(), status.value(), e.getMessage());
        ModelAndView mav = new ModelAndView("error", status);
        mav.addObject("status", status.value());
        mav.addObject("error", status.getReasonPhrase());
        mav.addObject("message", e.getMessage());
        mav.addObject("path", req.getRequestURI());
        return mav;
    }
}
