package ua.edu.catalog.persistence;

import ua.edu.catalog.core.port.CatalogRepositoryPort;
import ua.edu.catalog.core.port.CommentRepositoryPort;
import ua.edu.catalog.core.port.RepositoryProvider;

/**
 * Точка підключення JDBC-адаптерів. Реєструється у
 * META-INF/services/ua.edu.catalog.core.port.RepositoryProvider і знаходиться через ServiceLoader.
 */
public class JdbcRepositoryProvider implements RepositoryProvider {

    public static final String URL_PROPERTY = "catalog.db.url";
    public static final String DEFAULT_URL = "jdbc:h2:file:./data/catalog;AUTO_SERVER=TRUE";

    private final H2Database database;
    private final JdbcCatalogRepository catalog;
    private final JdbcCommentRepository comments;

    /** Конструктор для ServiceLoader: URL береться із системної властивості catalog.db.url. */
    public JdbcRepositoryProvider() {
        this(System.getProperty(URL_PROPERTY, DEFAULT_URL));
    }

    public JdbcRepositoryProvider(String url) {
        this.database = new H2Database(url);
        this.catalog = new JdbcCatalogRepository(database.dataSource());
        this.comments = new JdbcCommentRepository(database.dataSource());
    }

    @Override
    public CatalogRepositoryPort catalogRepository() {
        return catalog;
    }

    @Override
    public CommentRepositoryPort commentRepository() {
        return comments;
    }

    @Override
    public void close() {
        database.close();
    }
}
