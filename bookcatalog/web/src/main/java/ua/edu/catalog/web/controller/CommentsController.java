package ua.edu.catalog.web.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import ua.edu.catalog.core.error.ValidationException;
import ua.edu.catalog.core.model.Comment;
import ua.edu.catalog.core.service.CommentService;
import ua.edu.catalog.web.dto.CommentRequest;
import ua.edu.catalog.web.dto.CommentView;

import java.net.URI;

/**
 * Додавання відгуку (замість CommentsServlet).
 * Приклад звичайного {@code @Controller}: без {@code @ResponseBody} Spring шукав би View,
 * тому JSON-відповідь позначено явно.
 */
@Controller
@RequestMapping("/comments")
public class CommentsController {

    private static final Logger log = LoggerFactory.getLogger(CommentsController.class);

    private final CommentService comments;

    public CommentsController(CommentService comments) {
        this.comments = comments;
    }

    /** POST /comments  {"bookId": 1, "author": "...", "text": "..."}  ->  201 + Location */
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<CommentView> add(@RequestBody CommentRequest body) {
        if (body.bookId() == null) {
            throw new ValidationException("bookId is required");
        }
        Comment c = comments.addComment(body.bookId(), body.author(), body.text());
        log.info("Comment created id={} bookId={} length={}", c.id(), c.bookId(), c.text().length());
        URI location = URI.create("/books/" + c.bookId() + "/comments/" + c.id());
        return ResponseEntity.created(location).body(CommentView.of(c, comments.canDelete(c)));
    }
}
