package ua.edu.catalog.web.dto;

/** Тіло POST /comments. bookId - Long, щоб відсутнє поле давало зрозумілу помилку 400. */
public record CommentRequest(Long bookId, String author, String text) {
}
