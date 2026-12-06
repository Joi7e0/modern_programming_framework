package ua.edu.catalog.web.controller;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.edu.catalog.core.error.ValidationException;
import ua.edu.catalog.core.model.Book;
import ua.edu.catalog.core.model.Comment;
import ua.edu.catalog.core.page.Page;
import ua.edu.catalog.core.page.PageRequest;
import ua.edu.catalog.core.service.CatalogService;
import ua.edu.catalog.core.service.CommentService;
import ua.edu.catalog.web.AppInit;
import ua.edu.catalog.web.http.Json;

import java.io.IOException;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * HTTP-контракти каталогу:
 * <pre>
 * GET    /books?q=&amp;page=&amp;size=&amp;sort=      список книг (JSON)
 * GET    /books/{id}                      сторінка книги (HTML для браузера, JSON для API)
 * GET    /books/{id}/comments             відгуки книги
 * POST   /books/{id}/comments             додати відгук          -> 201
 * DELETE /books/{id}/comments/{commentId} видалити відгук (24 год) -> 204 / 409
 * </pre>
 */
@WebServlet(urlPatterns = {"/books", "/books/*"})
public class BooksController extends ApiController {

    private static final Logger log = LoggerFactory.getLogger(BooksController.class);

    private CatalogService catalog;
    private CommentService comments;

    @Override
    public void init() throws ServletException {
        catalog = (CatalogService) getServletContext().getAttribute(AppInit.CATALOG_SERVICE);
        comments = (CommentService) getServletContext().getAttribute(AppInit.COMMENT_SERVICE);
        if (catalog == null || comments == null) {
            throw new ServletException("Services are not initialized (see AppInit)");
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        List<String> path = segments(req);
        if (path.isEmpty()) {
            listBooks(req, resp);
        } else if (path.size() == 1) {
            long id = parseId(path.get(0), "book id");
            // Одна адреса віддає і HTML, і JSON: без Vary браузер може взяти з кешу не той варіант
            resp.setHeader("Vary", "Accept");
            resp.setHeader("Cache-Control", "no-store");
            if (wantsHtml(req)) {
                catalog.getBook(id); // 404 ще до віддачі сторінки
                req.getRequestDispatcher("/book.html").forward(req, resp);
            } else {
                showBook(id, resp);
            }
        } else if (path.size() == 2 && path.get(1).equals("comments")) {
            long bookId = parseId(path.get(0), "book id");
            writeJson(resp, 200, commentViews(comments.listComments(bookId)));
        } else {
            throw notFound(req);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        List<String> path = segments(req);
        if (path.size() != 2 || !path.get(1).equals("comments")) {
            throw path.isEmpty() ? methodNotAllowed(req) : notFound(req);
        }
        long bookId = parseId(path.get(0), "book id");

        String author;
        String text;
        String contentType = req.getContentType();
        if (contentType != null && contentType.toLowerCase().startsWith("application/json")) {
            JsonNode body = Json.MAPPER.readTree(req.getInputStream());
            author = body != null && body.hasNonNull("author") ? body.get("author").asText() : null;
            text = body != null && body.hasNonNull("text") ? body.get("text").asText() : null;
        } else {
            author = req.getParameter("author");
            text = req.getParameter("text");
        }

        Comment c = comments.addComment(bookId, author, text);
        log.info("Comment created id={} bookId={} author='{}' length={}",
                c.id(), c.bookId(), c.author(), c.text().length());
        resp.setHeader("Location", "/books/" + bookId + "/comments/" + c.id());
        writeJson(resp, 201, commentView(c));
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) {
        List<String> path = segments(req);
        if (path.size() != 3 || !path.get(1).equals("comments")) {
            throw notFound(req);
        }
        long bookId = parseId(path.get(0), "book id");
        long commentId = parseId(path.get(2), "comment id");

        Comment deleted = comments.deleteComment(bookId, commentId);
        log.info("Comment deleted id={} bookId={} author='{}' ageMinutes={}",
                deleted.id(), deleted.bookId(), deleted.author(), comments.age(deleted).toMinutes());
        resp.setStatus(204);
    }

    // ---------------------------------------------------------------------------------------------

    private void listBooks(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int page = intParam(req, "page", PageRequest.DEFAULT_PAGE);
        int size = intParam(req, "size", PageRequest.DEFAULT_SIZE);
        PageRequest request = PageRequest.of(page, size, req.getParameter("sort"));
        String q = req.getParameter("q");

        Page<Book> result = catalog.search(q, request);

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("q", q == null || q.isBlank() ? null : q.strip());
        body.put("sort", request.sort());
        body.put("page", result.page());
        body.put("size", result.size());
        body.put("totalItems", result.totalItems());
        body.put("totalPages", result.totalPages());
        body.put("items", result.items());
        writeJson(resp, 200, body);
    }

    private void showBook(long id, HttpServletResponse resp) throws IOException {
        Book book = catalog.getBook(id);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("book", book);
        body.put("comments", commentViews(comments.listComments(id)));
        body.put("deleteWindowHours", CommentService.DELETE_WINDOW.toHours());
        writeJson(resp, 200, body);
    }

    private List<Map<String, Object>> commentViews(List<Comment> list) {
        return list.stream().map(this::commentView).toList();
    }

    private Map<String, Object> commentView(Comment c) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", c.id());
        m.put("bookId", c.bookId());
        m.put("author", c.author());
        m.put("text", c.text());
        m.put("createdAt", c.createdAt());
        m.put("deletable", comments.canDelete(c));
        return m;
    }

    private static List<String> segments(HttpServletRequest req) {
        String info = req.getPathInfo();
        if (info == null) {
            return List.of();
        }
        return Arrays.stream(info.split("/")).filter(s -> !s.isEmpty()).toList();
    }

    private static boolean wantsHtml(HttpServletRequest req) {
        String accept = req.getHeader("Accept");
        return accept != null && accept.contains("text/html");
    }

    private static long parseId(String raw, String name) {
        try {
            return Long.parseLong(raw);
        } catch (NumberFormatException e) {
            throw new ValidationException(name + " must be a number: '" + raw + "'");
        }
    }

    private static int intParam(HttpServletRequest req, String name, int defaultValue) {
        String raw = req.getParameter(name);
        if (raw == null || raw.isBlank()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(raw.strip());
        } catch (NumberFormatException e) {
            throw new ValidationException(name + " must be an integer: '" + raw + "'");
        }
    }
}
