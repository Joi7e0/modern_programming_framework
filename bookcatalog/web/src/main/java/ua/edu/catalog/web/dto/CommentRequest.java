package ua.edu.catalog.web.dto;

/** Тіло POST /api/comments. Автор - поточний користувач (лаба 9). bookId - Long, щоб відсутнє поле давало 400. */
public record CommentRequest(Long bookId, String text) {
}
