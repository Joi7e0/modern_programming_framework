package ua.edu.guestbook;

/**
 * Один відгук у книзі. Record автоматично серіалізується Jackson'ом у JSON:
 * {"id":1,"author":"...","text":"...","createdAt":"2026-12-06T17:45:00"}
 */
public record Comment(long id, String author, String text, String createdAt) {
}
