package ua.edu.catalog.boot.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Фільтр-бін ({@code @Component}): Spring Boot сам реєструє його у вбудованому Tomcat.
 * Логує кожен запит і відповідь (аналог app.before()/app.after() з Javalin).
 */
@Component
public class RequestLogFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(RequestLogFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse resp, FilterChain chain)
            throws ServletException, IOException {
        long start = System.nanoTime();
        String query = req.getQueryString();
        String target = req.getRequestURI() + (query == null ? "" : "?" + query);
        log.info("--> {} {}", req.getMethod(), target);
        try {
            chain.doFilter(req, resp);
        } finally {
            long ms = (System.nanoTime() - start) / 1_000_000;
            log.info("<-- {} {} {} ({} ms)", resp.getStatus(), req.getMethod(), req.getRequestURI(), ms);
        }
    }
}
