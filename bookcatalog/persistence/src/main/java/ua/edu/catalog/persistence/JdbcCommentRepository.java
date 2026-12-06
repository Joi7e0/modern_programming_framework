package ua.edu.catalog.persistence;

import ua.edu.catalog.core.model.Comment;
import ua.edu.catalog.core.port.CommentRepositoryPort;
import ua.edu.catalog.core.port.RepositoryException;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** JDBC-реалізація порту відгуків. */
public class JdbcCommentRepository implements CommentRepositoryPort {

    private static final String COLUMNS = "id, book_id, author, text, created_at";

    private final DataSource ds;

    public JdbcCommentRepository(DataSource ds) {
        this.ds = ds;
    }

    @Override
    public List<Comment> findByBookId(long bookId) {
        String sql = "SELECT " + COLUMNS + " FROM comments WHERE book_id = ? ORDER BY created_at DESC, id DESC";
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, bookId);
            List<Comment> result = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(map(rs));
                }
            }
            return result;
        } catch (SQLException e) {
            throw new RepositoryException("Failed to load comments of book " + bookId, e);
        }
    }

    @Override
    public Optional<Comment> findById(long id) {
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT " + COLUMNS + " FROM comments WHERE id = ?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RepositoryException("Failed to load comment " + id, e);
        }
    }

    @Override
    public Comment save(long bookId, String author, String text, Instant createdAt) {
        String sql = "INSERT INTO comments (book_id, author, text, created_at) VALUES (?, ?, ?, ?)";
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, bookId);
            ps.setString(2, author);
            ps.setString(3, text);
            ps.setObject(4, OffsetDateTime.ofInstant(createdAt, ZoneOffset.UTC));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("No generated key returned");
                }
                return new Comment(keys.getLong(1), bookId, author, text, createdAt);
            }
        } catch (SQLException e) {
            throw new RepositoryException("Failed to save comment for book " + bookId, e);
        }
    }

    @Override
    public boolean deleteById(long id) {
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM comments WHERE id = ?")) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RepositoryException("Failed to delete comment " + id, e);
        }
    }

    private static Comment map(ResultSet rs) throws SQLException {
        return new Comment(rs.getLong("id"), rs.getLong("book_id"), rs.getString("author"),
                rs.getString("text"), rs.getObject("created_at", OffsetDateTime.class).toInstant());
    }
}
