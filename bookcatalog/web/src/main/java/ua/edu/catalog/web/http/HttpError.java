package ua.edu.catalog.web.http;

/** Помилка рівня HTTP, яка не є доменною (невідомий шлях, непідтримуваний метод). */
public class HttpError extends RuntimeException {

    private final int status;

    public HttpError(int status, String message) {
        super(message);
        this.status = status;
    }

    public int status() {
        return status;
    }
}
