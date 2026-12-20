package ua.edu.catalog.persistence;

import ua.edu.catalog.core.model.Book;
import ua.edu.catalog.core.page.Page;
import ua.edu.catalog.core.page.PageRequest;
import ua.edu.catalog.core.port.CatalogRepositoryPort;
import ua.edu.catalog.core.port.RepositoryException;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/** JDBC-реалізація порту каталогу. */
public class JdbcCatalogRepository implements CatalogRepositoryPort {

    /** Біла множина колонок для ORDER BY: значення від користувача ніколи не потрапляє в SQL напряму. */
    private static final Map<String, String> SORT_COLUMNS = Map.of(
            "id", "id", "title", "title", "author", "author", "year", "pub_year");

    private static final String COLUMNS = "id, title, author, pub_year, description";
    private static final String FILTER = " WHERE LOWER(title) LIKE ? ESCAPE '\\' OR LOWER(author) LIKE ? ESCAPE '\\'";

    private final DataSource ds;

    public JdbcCatalogRepository(DataSource ds) {
        this.ds = ds;
    }

    @Override
    public Page<Book> search(String query, PageRequest request) {
        String column = SORT_COLUMNS.get(request.sortField());
        if (column == null) {
            throw new IllegalArgumentException("Unsupported sort field: " + request.sortField());
        }
        String where = query == null ? "" : FILTER;
        String pattern = query == null ? null : "%" + escapeLike(query.toLowerCase(Locale.ROOT)) + "%";
        String direction = request.ascending() ? "ASC" : "DESC";

        String countSql = "SELECT COUNT(*) FROM books" + where;
        String pageSql = "SELECT " + COLUMNS + " FROM books" + where
                + " ORDER BY " + column + " " + direction + ", id ASC LIMIT ? OFFSET ?";

        try (Connection c = ds.getConnection()) {
            long total;
            try (PreparedStatement ps = c.prepareStatement(countSql)) {
                int i = bindFilter(ps, pattern);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    total = rs.getLong(1);
                }
            }
            List<Book> items = new ArrayList<>();
            try (PreparedStatement ps = c.prepareStatement(pageSql)) {
                int i = bindFilter(ps, pattern);
                ps.setInt(i++, request.size());
                ps.setLong(i, request.offset());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        items.add(map(rs));
                    }
                }
            }
            return Page.of(items, request, total);
        } catch (SQLException e) {
            throw new RepositoryException("Failed to search books", e);
        }
    }

    @Override
    public Optional<Book> findById(long id) {
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT " + COLUMNS + " FROM books WHERE id = ?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RepositoryException("Failed to load book " + id, e);
        }
    }

    @Override
    public Book save(String title, String author, int year, String description) {
        String sql = "INSERT INTO books (title, author, pub_year, description) VALUES (?, ?, ?, ?)";
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, title);
            ps.setString(2, author);
            ps.setInt(3, year);
            if (description == null) {
                ps.setNull(4, Types.VARCHAR);
            } else {
                ps.setString(4, description);
            }
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("No generated key returned");
                }
                return new Book(keys.getLong(1), title, author, year, description);
            }
        } catch (SQLException e) {
            throw new RepositoryException("Failed to save book " + title, e);
        }
    }

    /** Підставляє шаблон пошуку; повертає індекс наступного параметра. */
    private static int bindFilter(PreparedStatement ps, String pattern) throws SQLException {
        if (pattern == null) {
            return 1;
        }
        ps.setString(1, pattern);
        ps.setString(2, pattern);
        return 3;
    }

    static String escapeLike(String s) {
        return s.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }

    private static Book map(ResultSet rs) throws SQLException {
        return new Book(rs.getLong("id"), rs.getString("title"), rs.getString("author"),
                rs.getInt("pub_year"), rs.getString("description"));
    }
}
