package ua.edu.catalog.web.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.edu.catalog.core.error.BusinessRuleException;
import ua.edu.catalog.core.error.NotFoundException;
import ua.edu.catalog.core.error.ValidationException;
import ua.edu.catalog.web.http.ApiError;
import ua.edu.catalog.web.http.HttpError;
import ua.edu.catalog.web.http.Json;

import java.io.IOException;

/**
 * Базовий контролер: UTF-8, JSON-відповіді та єдина точка перетворення винятків на HTTP-коди.
 * 4xx логуються як WARN, 5xx — як ERROR зі стек-трейсом.
 */
public abstract class ApiController extends HttpServlet {

    private static final Logger log = LoggerFactory.getLogger(ApiController.class);

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (req.getCharacterEncoding() == null) {
            req.setCharacterEncoding("UTF-8");
        }
        try {
            super.service(req, resp);
        } catch (ValidationException | JsonProcessingException e) {
            sendError(req, resp, 400, e instanceof JsonProcessingException ? "Malformed JSON body" : e.getMessage(), null);
        } catch (NotFoundException e) {
            sendError(req, resp, 404, e.getMessage(), null);
        } catch (BusinessRuleException e) {
            sendError(req, resp, 409, e.getMessage(), null);
        } catch (HttpError e) {
            sendError(req, resp, e.status(), e.getMessage(), null);
        } catch (Exception e) {
            sendError(req, resp, 500, "Internal server error", e);
        }
    }

    // За замовчуванням усі методи заборонені — підкласи перевизначають потрібні.
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        throw methodNotAllowed(req);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        throw methodNotAllowed(req);
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        throw methodNotAllowed(req);
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        throw methodNotAllowed(req);
    }

    protected static HttpError methodNotAllowed(HttpServletRequest req) {
        return new HttpError(405, "Method " + req.getMethod() + " is not supported for " + req.getRequestURI());
    }

    protected static HttpError notFound(HttpServletRequest req) {
        return new HttpError(404, "Resource " + req.getRequestURI() + " not found");
    }

    protected static void writeJson(HttpServletResponse resp, int status, Object body) throws IOException {
        resp.setStatus(status);
        resp.setContentType(Json.CONTENT_TYPE);
        resp.setCharacterEncoding("UTF-8");
        Json.MAPPER.writeValue(resp.getOutputStream(), body);
    }

    private static void sendError(HttpServletRequest req, HttpServletResponse resp, int status,
                                  String message, Exception cause) throws IOException {
        String path = req.getRequestURI();
        if (status >= 500) {
            log.error("{} {} -> {} {}", req.getMethod(), path, status, ApiError.reason(status), cause);
        } else {
            log.warn("{} {} -> {} {}: {}", req.getMethod(), path, status, ApiError.reason(status), message);
        }
        if (resp.isCommitted()) {
            return;
        }
        resp.reset();
        writeJson(resp, status, ApiError.of(status, message, path));
    }
}
