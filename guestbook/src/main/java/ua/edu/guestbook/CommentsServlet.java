package ua.edu.guestbook;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

/**
 * REST-подібний ендпоїнт /comments.
 *  GET  — повертає JSON-масив відгуків (останні зверху), 200.
 *  POST — додає відгук; 204 без тіла / 400 валідація / 500 збій БД.
 *
 * POST приймає або форму (application/x-www-form-urlencoded),
 * або JSON {"author":"...","text":"..."}.
 */
@WebServlet("/comments")
public class CommentsServlet extends HttpServlet {

    private static final Logger log = LoggerFactory.getLogger(CommentsServlet.class);

    static final int AUTHOR_MAX = 64;
    static final int TEXT_MAX = 1000;

    private final ObjectMapper mapper = new ObjectMapper();
    private CommentDao dao;

    @Override
    public void init() throws ServletException {
        dao = (CommentDao) getServletContext().getAttribute(AppInit.DAO_ATTR);
        if (dao == null) {
            throw new ServletException("CommentDao is not initialized (see AppInit)");
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            var comments = dao.findAll();
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.setContentType("application/json");
            resp.setCharacterEncoding("UTF-8");
            mapper.writeValue(resp.getOutputStream(), comments);
        } catch (SQLException e) {
            log.error("Failed to load comments", e);
            sendError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Database error");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");

        String author;
        String text;
        String contentType = req.getContentType();
        if (contentType != null && contentType.toLowerCase().startsWith("application/json")) {
            JsonNode body;
            try {
                body = mapper.readTree(req.getInputStream());
            } catch (IOException e) {
                sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Malformed JSON");
                return;
            }
            author = body != null && body.hasNonNull("author") ? body.get("author").asText() : null;
            text = body != null && body.hasNonNull("text") ? body.get("text").asText() : null;
        } else {
            author = req.getParameter("author");
            text = req.getParameter("text");
        }

        author = author == null ? "" : author.strip();
        text = text == null ? "" : text.strip();

        String error = validate(author, text);
        if (error != null) {
            log.warn("Validation failed: {}", error);
            sendError(resp, HttpServletResponse.SC_BAD_REQUEST, error);
            return;
        }

        try {
            long id = dao.insert(author, text);
            log.info("New comment id={} author='{}' length={}", id, author, text.length());
            resp.setStatus(HttpServletResponse.SC_NO_CONTENT); // 204, тіла немає
        } catch (SQLException e) {
            log.error("Failed to save comment from '{}'", author, e);
            sendError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Database error");
        }
    }

    static String validate(String author, String text) {
        if (author.isEmpty()) return "author is required";
        if (author.length() > AUTHOR_MAX) return "author must be at most " + AUTHOR_MAX + " characters";
        if (text.isEmpty()) return "text is required";
        if (text.length() > TEXT_MAX) return "text must be at most " + TEXT_MAX + " characters";
        return null;
    }

    private void sendError(HttpServletResponse resp, int status, String message) throws IOException {
        resp.setStatus(status);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        mapper.writeValue(resp.getOutputStream(), Map.of("error", message));
    }
}
