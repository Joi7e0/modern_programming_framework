package ua.edu.traveler.web;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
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
    ModelAndView forbidden(ForbiddenOperationException e) {
        log.warn("Відмовлено в доступі: {}", e.getMessage());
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

    @ExceptionHandler({DataAccessException.class, CannotCreateTransactionException.class})
    ModelAndView database(Exception e) {
        log.error("Помилка бази даних", e);
        return page(HttpStatus.SERVICE_UNAVAILABLE, "База даних тимчасово недоступна. Спробуйте пізніше.");
    }

    private static ModelAndView page(HttpStatus status, String message) {
        ModelAndView view = new ModelAndView("error", status);
        view.addObject("status", status.value());
        view.addObject("message", message);
        return view;
    }
}
