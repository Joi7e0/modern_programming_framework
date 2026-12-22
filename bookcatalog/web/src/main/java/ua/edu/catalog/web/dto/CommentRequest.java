package ua.edu.catalog.web.dto;

/** Тіло POST /api/comments. bookId і userId - Long, щоб відсутнє поле давало зрозумілу помилку 400. */
public record CommentRequest(Long bookId, Long userId, String text) {
}
