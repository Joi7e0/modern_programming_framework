package ua.edu.catalog.boot.web;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ua.edu.catalog.boot.service.CommentView;
import ua.edu.catalog.boot.service.LibraryService;
import ua.edu.catalog.core.model.Book;
import ua.edu.catalog.core.page.Page;

import java.net.URI;
import java.util.List;
import java.util.Map;

/** REST API каталогу (ті самі маршрути, що в лабах 2 і 3). */
@RestController
@RequestMapping("/books")
public class BookController {

    private final LibraryService library;

    /** Ін'єкція через конструктор. */
    public BookController(LibraryService library) {
        this.library = library;
    }

    @GetMapping
    public Page<Book> list(@RequestParam(name = "q", required = false) String q,
                           @RequestParam(name = "page", required = false) Integer page,
                           @RequestParam(name = "size", required = false) Integer size,
                           @RequestParam(name = "sort", required = false) String sort) {
        return library.search(q, page, size, sort);
    }

    @GetMapping("/{id}")
    public Map<String, Object> show(@PathVariable("id") long id) {
        return library.bookDetails(id);
    }

    @GetMapping("/{id}/comments")
    public List<CommentView> comments(@PathVariable("id") long id) {
        return library.comments(id);
    }

    @PostMapping(path = "/{id}/comments", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CommentView> add(@PathVariable("id") long id, @RequestBody CommentRequest body) {
        CommentView c = library.addComment(id, body.author(), body.text());
        return ResponseEntity.created(URI.create("/books/" + id + "/comments/" + c.id())).body(c);
    }

    @DeleteMapping("/{id}/comments/{commentId}")
    public ResponseEntity<Void> delete(@PathVariable("id") long id, @PathVariable("commentId") long commentId) {
        library.deleteComment(id, commentId);
        return ResponseEntity.noContent().build();
    }
}
