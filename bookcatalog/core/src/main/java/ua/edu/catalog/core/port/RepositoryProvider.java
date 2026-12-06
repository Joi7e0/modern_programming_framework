package ua.edu.catalog.core.port;

/**
 * SPI для підключення реалізацій портів без прямої залежності web -> persistence.
 * Реалізацію знаходить java.util.ServiceLoader (META-INF/services у модулі persistence).
 */
public interface RepositoryProvider extends AutoCloseable {

    CatalogRepositoryPort catalogRepository();

    CommentRepositoryPort commentRepository();

    @Override
    void close();
}
