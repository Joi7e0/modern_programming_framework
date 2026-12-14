package ua.edu.catalog.web.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ua.edu.catalog.core.model.Book;
import ua.edu.catalog.core.model.Comment;
import ua.edu.catalog.core.page.Page;
import ua.edu.catalog.core.page.PageRequest;
import ua.edu.catalog.core.service.CatalogService;
import ua.edu.catalog.core.service.CommentService;
import ua.edu.catalog.web.dto.BookDetails;
import ua.edu.catalog.web.dto.CommentView;

import java.util.List;

/**
 * Книги і відгуки до них (замість сервлетів BooksServlet / BooksApiServlet).
 * {@code @RestController} = {@code @Controller} + {@code @ResponseBody}: результат методів
 * Jackson перетворює на JSON.
 */
@RestController
@RequestMapping("/books")
public class BooksController {

    private static final Logger log = LoggerFactory.getLogger(BooksController.class);

    private final CatalogService catalog;
    private final CommentService comments;
    private final int defaultPageSize;

    public BooksController(CatalogService catalog, CommentService comments,
                           @Value("${catalog.default-page-size:10}") int defaultPageSize) {
        this.catalog = catalog;
        this.comments = comments;
        this.defaultPageSize = defaultPageSize;
    }

    /** GET /books?q=&page=&size=&sort= */
    @GetMapping
    public Page<Book> list(@RequestParam(name = "q", required = false) String q,
                           @RequestParam(name = "page", defaultValue = "1") int page,
                           @RequestParam(name = "size", required = false) Integer size,
                           @RequestParam(name = "sort", required = false) String sort) {
        return catalog.search(q, PageRequest.of(page, size == null ? defaultPageSize : size, sort));
    }

    /** GET /books/{id}: книга з відгуками. */
    @GetMapping("/{id}")
    public BookDetails show(@PathVariable("id") long id) {
        Book book = catalog.getBook(id);
        return new BookDetails(book, commentsOf(id), CommentService.DELETE_WINDOW.toHours());
    }

    @GetMapping("/{id}/comments")
    public List<CommentView> comments(@PathVariable("id") long id) {
        return commentsOf(id);
    }

    @DeleteMapping("/{id}/comments/{commentId}")
    public ResponseEntity<Void> deleteComment(@PathVariable("id") long id,
                                              @PathVariable("commentId") long commentId) {
        Comment c = comments.deleteComment(id, commentId);
        log.info("Comment deleted id={} bookId={} ageMinutes={}", c.id(), c.bookId(), comments.age(c).toMinutes());
        return ResponseEntity.noContent().build();
    }

    private List<CommentView> commentsOf(long bookId) {
        return comments.listComments(bookId).stream()
                .map(c -> CommentView.of(c, comments.canDelete(c)))
                .toList();
    }
}
