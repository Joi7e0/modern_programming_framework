package ua.edu.traveler.web;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.CannotCreateTransactionException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.ModelAndView;
import ua.edu.traveler.service.error.BusinessRuleException;
import ua.edu.traveler.service.error.ForbiddenOperationException;
import ua.edu.traveler.service.error.NotFoundException;

/** Перетворює помилки на сторінку error.html з правильним HTTP-кодом, без технічних подробиць. */
@ControllerAdvice
class PageExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(PageExceptionHandler.class);

    @ExceptionHandler(NotFoundException.class)
    ModelAndView notFound(NotFoundException e) {
        return page(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(ForbiddenOperationException.class)
    ModelAndView forbidden(ForbiddenOperationException e, HttpServletRequest request) {
        log.warn("Відмовлено в доступі: {} {}, користувач {}",
                request.getMethod(), request.getRequestURI(), request.getRemoteUser());
        return page(HttpStatus.FORBIDDEN, e.getMessage());
    }

    @ExceptionHandler(BusinessRuleException.class)
    ModelAndView businessRule(BusinessRuleException e) {
        return page(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler({MethodArgumentTypeMismatchException.class, MissingServletRequestParameterException.class})
    ModelAndView badRequest(Exception e) {
        return page(HttpStatus.BAD_REQUEST, "Неправильна адреса або параметр запиту");
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    ModelAndView concurrentChange(OptimisticLockingFailureException e) {
        log.warn("Одночасна зміна: {}", e.getMessage());
        return page(HttpStatus.CONFLICT, "Ці дані щойно змінив хтось інший. Відкрийте сторінку ще раз.");
    }

    /** Решта помилок даних - це помилка застосунку, а не збій бази. */
    @ExceptionHandler(DataAccessException.class)
    ModelAndView dataError(DataAccessException e) {
        log.error("Помилка роботи з даними", e);
        return page(HttpStatus.INTERNAL_SERVER_ERROR, "Не вдалося виконати запит. Зміни не збережено.");
    }

    @ExceptionHandler({DataAccessResourceFailureException.class, CannotCreateTransactionException.class})
    ModelAndView databaseUnavailable(Exception e) {
        log.error("База даних недоступна", e);
        return page(HttpStatus.SERVICE_UNAVAILABLE, "База даних тимчасово недоступна. Спробуйте пізніше.");
    }

    private static ModelAndView page(HttpStatus status, String message) {
        ModelAndView view = new ModelAndView("error", status);
        view.addObject("status", status.value());
        view.addObject("message", message);
        return view;
    }
}
