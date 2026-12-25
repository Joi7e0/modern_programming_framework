package ua.edu.catalog.web.http;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Перехоплювач Spring MVC (реєструється у WebConfig): DispatcherServlet викликає його
 * до і після методу контролера. Логує запит, вибраний обробник і статус відповіді.
 */
@Component
public class RequestLogInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(RequestLogInterceptor.class);
    private static final String START = RequestLogInterceptor.class.getName() + ".start";

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse resp, Object handler) {
        req.setAttribute(START, System.nanoTime());
        String query = req.getQueryString();
        log.info("--> {} {}{} -> {}", req.getMethod(), req.getRequestURI(),
                query == null ? "" : "?" + query, handlerName(handler));
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest req, HttpServletResponse resp, Object handler, Exception ex) {
        Object start = req.getAttribute(START);
        long ms = start instanceof Long s ? (System.nanoTime() - s) / 1_000_000 : -1;
        log.info("<-- {} {} {} ({} ms)", resp.getStatus(), req.getMethod(), req.getRequestURI(), ms);
    }

    private static String handlerName(Object handler) {
        if (handler instanceof HandlerMethod hm) {
            return hm.getBeanType().getSimpleName() + "." + hm.getMethod().getName() + "()";
        }
        return handler.getClass().getSimpleName();
    }
}
