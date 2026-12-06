package ua.edu.catalog.web.http;

import java.time.Instant;

/** Уніфікований формат помилки для всіх відповідей 4xx/5xx. */
public record ApiError(String timestamp, int status, String error, String message, String path) {

    public static ApiError of(int status, String message, String path) {
        return new ApiError(Instant.now().toString(), status, reason(status), message, path);
    }

    public static String reason(int status) {
        return switch (status) {
            case 400 -> "Bad Request";
            case 404 -> "Not Found";
            case 405 -> "Method Not Allowed";
            case 409 -> "Conflict";
            case 415 -> "Unsupported Media Type";
            case 500 -> "Internal Server Error";
            default -> "HTTP " + status;
        };
    }
}
