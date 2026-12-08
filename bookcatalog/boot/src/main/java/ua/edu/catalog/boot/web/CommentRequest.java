package ua.edu.catalog.boot.web;

/** Тіло POST-запиту з відгуком. */
public record CommentRequest(String author, String text) {
}
