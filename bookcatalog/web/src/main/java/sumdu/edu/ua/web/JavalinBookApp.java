package sumdu.edu.ua.web;

import com.fasterxml.jackson.core.JsonProcessingException;
import io.javalin.Javalin;
import io.javalin.http.Context;
import io.javalin.http.HttpResponseException;
import io.javalin.json.JavalinJackson;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.edu.catalog.core.error.BusinessRuleException;
import ua.edu.catalog.core.error.NotFoundException;
import ua.edu.catalog.core.error.ValidationException;
import ua.edu.catalog.core.model.Book;
import ua.edu.catalog.core.model.Comment;
import ua.edu.catalog.core.page.Page;
import ua.edu.catalog.core.page.PageRequest;
import ua.edu.catalog.core.port.RepositoryProvider;
import ua.edu.catalog.core.service.CatalogService;
import ua.edu.catalog.core.service.CommentService;
import ua.edu.catalog.web.http.ApiError;
import ua.edu.catalog.web.http.Json;

import java.time.Clock;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.ServiceLoader;
import java.util.stream.Collectors;

/**
 * Лаба 3: той самий HTTP-рівень каталогу книг, але на мікрофреймворку Javalin.
 * core і persistence не змінювались: сервіси й репозиторії ті самі, що й у версії на сервлетах.
 *
 * <pre>
 * GET    /books?q=&amp;page=&amp;size=&amp;sort=      список книг
 * GET    /books/{id}                      книга з відгуками
 * GET    /books/{id}/comments             відгуки книги
 * POST   /books/{id}/comments             додати відгук          -> 201
 * DELETE /books/{id}/comments/{commentId} видалити відгук (24 год) -> 204 / 409
 * </pre>
 *
 * Запуск: mvn -pl web exec:java (після mvn install), адреса http://localhost:7070
 */
public class JavalinBookApp {

    public static final int PORT = 7070;
    private static final String JSON_UTF8 = "application/json;charset=UTF-8";
    private static final Logger log = LoggerFactory.getLogger(JavalinBookApp.class);

    private final CatalogService catalog;
    private final CommentService comments;

    public JavalinBookApp(CatalogService catalog, CommentService comments) {
        this.catalog = catalog;
        this.comments = comments;
    }

    public static void main(String[] args) {
        // Реалізацію портів знаходить ServiceLoader, як і в AppInit для сервлетів
        RepositoryProvider provider = ServiceLoader.load(RepositoryProvider.class)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No RepositoryProvider implementation on classpath"));
        CatalogService catalog = new CatalogService(provider.catalogRepository());
        CommentService comments = new CommentService(provider.commentRepository(), catalog, Clock.systemUTC());

        Javalin app = new JavalinBookApp(catalog, comments).create();
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            app.stop();
            provider.close();
        }));
        app.start(PORT);
        log.info("Javalin book catalog started on http://localhost:{}/books", PORT);
    }

    /** Створює і налаштовує застосунок: маршрути, middleware, обробку винятків. */
    public Javalin create() {
        Javalin app = Javalin.create(config -> {
            config.showJavalinBanner = false;
            // той самий ObjectMapper, що й у сервлетах: дати як ISO-рядки
            config.jsonMapper(new JavalinJackson(Json.MAPPER, false));
        });

        // ---- middleware ---------------------------------------------------------------------
        app.before(ctx -> {
            ctx.attribute("startNanos", System.nanoTime());
            String query = ctx.queryString() == null ? "" : "?" + ctx.queryString();
            log.info("--> {} {}{}", ctx.method(), ctx.path(), query);
        });
        app.after(ctx -> {
            Long start = ctx.attribute("startNanos");
            long ms = start == null ? 0 : (System.nanoTime() - start) / 1_000_000;
            log.info("<-- {} {} {} ({} ms)", ctx.statusCode(), ctx.method(), ctx.path(), ms);
        });

        // ---- маршрути -----------------------------------------------------------------------
        app.get("/books", this::listBooks);
        app.get("/books/{id}", this::showBook);
        app.get("/books/{id}/comments", this::listComments);
        app.post("/books/{id}/comments", this::addComment);
        app.delete("/books/{id}/comments/{commentId}", this::deleteComment);

        // ---- централізована обробка винятків ------------------------------------------------
        app.exception(ValidationException.class, (e, ctx) -> error(ctx, 400, e.getMessage(), null));
        app.exception(io.javalin.validation.ValidationException.class,
                (e, ctx) -> error(ctx, 400, validationMessage(e), null));
        app.exception(JsonProcessingException.class, (e, ctx) -> error(ctx, 400, "Malformed JSON body", null));
        app.exception(NotFoundException.class, (e, ctx) -> error(ctx, 404, e.getMessage(), null));
        app.exception(BusinessRuleException.class, (e, ctx) -> error(ctx, 409, e.getMessage(), null));
        app.exception(HttpResponseException.class, (e, ctx) -> error(ctx, e.getStatus(), e.getMessage(), null));
        app.exception(Exception.class, (e, ctx) -> error(ctx, 500, "Internal server error", e));
        return app;
    }

    // ---- обробники (handlers) ---------------------------------------------------------------

    private void listBooks(Context ctx) {
        // query-параметри: рядок і числа з перевіркою та значенням за замовчуванням
        String q = ctx.queryParam("q");
        int page = ctx.queryParamAsClass("page", Integer.class).getOrDefault(PageRequest.DEFAULT_PAGE);
        int size = ctx.queryParamAsClass("size", Integer.class).getOrDefault(PageRequest.DEFAULT_SIZE);
        PageRequest request = PageRequest.of(page, size, ctx.queryParam("sort"));

        Page<Book> result = catalog.search(q, request);

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("q", q == null || q.isBlank() ? null : q.strip());
        body.put("sort", request.sort());
        body.put("page", result.page());
        body.put("size", result.size());
        body.put("totalItems", result.totalItems());
        body.put("totalPages", result.totalPages());
        body.put("items", result.items());
        json(ctx, 200, body);
    }

    private void showBook(Context ctx) {
        long id = bookId(ctx);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("book", catalog.getBook(id));
        body.put("comments", views(comments.listComments(id)));
        body.put("deleteWindowHours", CommentService.DELETE_WINDOW.toHours());
        json(ctx, 200, body);
    }

    private void listComments(Context ctx) {
        json(ctx, 200, views(comments.listComments(bookId(ctx))));
    }

    private void addComment(Context ctx) {
        long bookId = bookId(ctx);
        String author;
        String text;
        String type = ctx.contentType();
        if (type != null && type.toLowerCase().startsWith("application/json")) {
            CommentRequest req = ctx.bodyAsClass(CommentRequest.class);   // тіло запиту -> об'єкт
            author = req == null ? null : req.author();
            text = req == null ? null : req.text();
        } else {
            author = ctx.formParam("author");                             // або звичайна форма
            text = ctx.formParam("text");
        }

        Comment c = comments.addComment(bookId, author, text);
        log.info("Comment created id={} bookId={} author='{}' length={}",
                c.id(), c.bookId(), c.author(), c.text().length());
        ctx.header("Location", "/books/" + bookId + "/comments/" + c.id());
        json(ctx, 201, view(c));
    }

    private void deleteComment(Context ctx) {
        long bookId = bookId(ctx);
        long commentId = ctx.pathParamAsClass("commentId", Long.class).get();

        Comment deleted = comments.deleteComment(bookId, commentId);
        log.info("Comment deleted id={} bookId={} author='{}' ageMinutes={}",
                deleted.id(), deleted.bookId(), deleted.author(), comments.age(deleted).toMinutes());
        ctx.status(204);
    }

    // ---- допоміжне ----------------------------------------------------------------------------

    /** Тіло POST-запиту з відгуком. */
    public record CommentRequest(String author, String text) {
    }

    private static long bookId(Context ctx) {
        // path-параметр із перевіркою типу: "abc" -> io.javalin.validation.ValidationException -> 400
        return ctx.pathParamAsClass("id", Long.class).get();
    }

    private List<Map<String, Object>> views(List<Comment> list) {
        return list.stream().map(this::view).toList();
    }

    private Map<String, Object> view(Comment c) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", c.id());
        m.put("bookId", c.bookId());
        m.put("author", c.author());
        m.put("text", c.text());
        m.put("createdAt", c.createdAt());
        m.put("deletable", comments.canDelete(c));
        return m;
    }

    private static void json(Context ctx, int status, Object body) {
        ctx.status(status).json(body);
        ctx.contentType(JSON_UTF8);
    }

    private static String validationMessage(io.javalin.validation.ValidationException e) {
        return e.getErrors().entrySet().stream()
                .map(en -> en.getKey() + ": " + en.getValue().stream()
                        .map(err -> err.getMessage()).collect(Collectors.joining(", ")))
                .collect(Collectors.joining("; "));
    }

    /** Єдиний JSON-формат помилки (той самий ApiError, що й у сервлетах). 4xx -> WARN, 5xx -> ERROR. */
    private static void error(Context ctx, int status, String message, Exception cause) {
        if (status >= 500) {
            log.error("{} {} -> {} {}", ctx.method(), ctx.path(), status, ApiError.reason(status), cause);
        } else {
            log.warn("{} {} -> {} {}: {}", ctx.method(), ctx.path(), status, ApiError.reason(status), message);
        }
        json(ctx, status, ApiError.of(status, message, ctx.path()));
    }
}
