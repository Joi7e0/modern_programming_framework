package ua.edu.catalog.web.http;

import java.time.Instant;

/**
 * Єдиний формат помилки JSON API (лаба 10): {"error": "текст", "status": 400, "path": "/...", "timestamp": "..."}.
 * error - зрозуміле повідомлення для клієнта (текст винятку), status - HTTP-код.
 */
public record ApiError(String error, int status, String path, String timestamp) {

    public static ApiError of(int status, String message, String path) {
        return new ApiError(message, status, path, Instant.now().toString());
    }
}
