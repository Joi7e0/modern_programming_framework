package ua.edu.catalog.web.controller.api;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ua.edu.catalog.core.error.ValidationException;
import ua.edu.catalog.core.model.Comment;
import ua.edu.catalog.core.service.CommentService;
import ua.edu.catalog.web.dto.CommentRequest;
import ua.edu.catalog.web.dto.CommentView;

import java.net.URI;

/** JSON API відгуків (з лаби 5, перенесено на /api/comments). */
@RestController
@RequestMapping("/api/comments")
public class CommentsApiController {

    private static final Logger log = LoggerFactory.getLogger(CommentsApiController.class);

    private final CommentService comments;

    public CommentsApiController(CommentService comments) {
        this.comments = comments;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CommentView> add(@RequestBody CommentRequest body) {
        if (body.bookId() == null) {
            throw new ValidationException("bookId is required");
        }
        if (body.userId() == null) {
            throw new ValidationException("userId is required");
        }
        Comment c = comments.addComment(body.bookId(), body.userId(), body.text());
        log.info("Comment created id={} bookId={} userId={} length={}", c.id(), c.bookId(), c.userId(),
                c.text().length());
        URI location = URI.create("/api/books/" + c.bookId() + "/comments/" + c.id());
        return ResponseEntity.created(location).body(CommentView.of(c, comments.canDelete(c)));
    }
}
