package ua.edu.catalog.boot.service;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ua.edu.catalog.boot.config.CatalogProperties;
import ua.edu.catalog.boot.repository.StatsRepository;
import ua.edu.catalog.core.model.Book;
import ua.edu.catalog.core.model.Comment;
import ua.edu.catalog.core.page.Page;
import ua.edu.catalog.core.page.PageRequest;
import ua.edu.catalog.core.service.CatalogService;
import ua.edu.catalog.core.service.CommentService;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Сервіс застосунку: об'єднує сервіси core, статистику і налаштування.
 * Усі залежності приходять через конструктор.
 */
@Service
public class LibraryService {

    private static final Logger log = LoggerFactory.getLogger(LibraryService.class);

    private final CatalogService catalog;
    private final CommentService comments;
    private final StatsRepository stats;
    private final CatalogProperties props;

    public LibraryService(CatalogService catalog, CommentService comments,
                          StatsRepository stats, CatalogProperties props) {
        this.catalog = catalog;
        this.comments = comments;
        this.stats = stats;
        this.props = props;
    }

    /** Життєвий цикл: викликається після створення біна і ін'єкції залежностей. */
    @PostConstruct
    void init() {
        log.info("LibraryService ready: default page size = {}", props.defaultPageSize());
    }

    /** Життєвий цикл: викликається перед знищенням біна (зупинка застосунку). */
    @PreDestroy
    void shutdown() {
        log.info("LibraryService stopped");
    }

    public Page<Book> search(String q, Integer page, Integer size, String sort) {
        PageRequest request = PageRequest.of(
                page == null ? PageRequest.DEFAULT_PAGE : page,
                size == null ? props.defaultPageSize() : size,
                sort);
        return catalog.search(q, request);
    }

    public Map<String, Object> bookDetails(long id) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("book", catalog.getBook(id));
        body.put("comments", comments(id));
        body.put("deleteWindowHours", CommentService.DELETE_WINDOW.toHours());
        return body;
    }

    public List<CommentView> comments(long bookId) {
        return comments.listComments(bookId).stream().map(this::view).toList();
    }

    public CommentView addComment(long bookId, String author, String text) {
        Comment c = comments.addComment(bookId, author, text);
        log.info("Comment created id={} bookId={} length={}", c.id(), c.bookId(), c.text().length());
        return view(c);
    }

    public void deleteComment(long bookId, long commentId) {
        Comment c = comments.deleteComment(bookId, commentId);
        log.info("Comment deleted id={} bookId={} ageMinutes={}", c.id(), c.bookId(), comments.age(c).toMinutes());
    }

    public long countBooks() {
        return stats.countBooks();
    }

    public long countComments() {
        return stats.countComments();
    }

    private CommentView view(Comment c) {
        return new CommentView(c.id(), c.bookId(), c.author(), c.text(), c.createdAt(), comments.canDelete(c));
    }
}
