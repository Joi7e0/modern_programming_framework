package ua.edu.traveler.service.error;

/** Поки форма була відкрита, запис змінив хтось інший. */
public class ConcurrentEditException extends RuntimeException {
    public ConcurrentEditException() {
        super("Поки ви редагували, ці дані вже змінили. Відкрийте актуальну версію та повторіть зміни.");
    }
}
