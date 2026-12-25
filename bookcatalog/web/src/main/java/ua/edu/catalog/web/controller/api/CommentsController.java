package ua.edu.catalog.web.controller.api;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ua.edu.catalog.core.service.CommentService;

import java.time.Instant;
import java.util.Map;

/**
 * Лаба 10: POST /comments/delete?bookId=1&commentId=2&createdAt=2026-12-25T10:00:00Z (лише ADMIN, HTTP Basic).
 * Параметри необов'язкові для Spring: відсутні id стають 0, і їх відхиляє сервіс (InvalidCommentDeleteException),
 * тож помилку формує GlobalApiExceptionHandler у єдиному форматі.
 */
@RestController
@RequestMapping("/comments")
public class CommentsController {

    private static final Logger log = LoggerFactory.getLogger(CommentsController.class);

    private final CommentService commentService;

    public CommentsController(CommentService commentService) {
        this.commentService = commentService;
    }

    @PostMapping("/delete")
    public Map<String, Object> delete(@RequestParam(name = "bookId", required = false) Long bookId,
                                      @RequestParam(name = "commentId", required = false) Long commentId,
                                      @RequestParam(name = "createdAt", required = false) Instant createdAt) {
        long book = bookId == null ? 0 : bookId;
        long comment = commentId == null ? 0 : commentId;
        commentService.delete(book, comment, createdAt);
        log.info("Comment deleted via /comments/delete bookId={} commentId={}", book, comment);
        return Map.of("deleted", true, "bookId", book, "commentId", comment);
    }
}
