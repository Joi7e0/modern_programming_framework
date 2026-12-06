package ua.edu.catalog.persistence;

import org.h2.jdbcx.JdbcConnectionPool;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.edu.catalog.core.port.RepositoryException;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;

/** Пул з'єднань H2, створення схеми і початкові дані. */
public class H2Database implements AutoCloseable {

    private static final Logger log = LoggerFactory.getLogger(H2Database.class);
    private static final String SCHEMA = "/db/catalog-schema.sql";

    private final JdbcConnectionPool pool;

    public H2Database(String url) {
        this.pool = JdbcConnectionPool.create(url, "sa", "");
        try {
            createSchema();
            int seeded = seedIfEmpty();
            log.info("H2 database ready: {} (seeded {} books)", url, seeded);
        } catch (SQLException | IOException e) {
            pool.dispose();
            throw new RepositoryException("Cannot initialize database " + url, e);
        }
    }

    public DataSource dataSource() {
        return pool;
    }

    private void createSchema() throws SQLException, IOException {
        String ddl;
        try (InputStream in = H2Database.class.getResourceAsStream(SCHEMA)) {
            if (in == null) {
                throw new IOException("Resource not found: " + SCHEMA);
            }
            ddl = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
        try (Connection c = pool.getConnection(); Statement st = c.createStatement()) {
            for (String sql : ddl.split(";")) {
                if (!sql.isBlank()) {
                    st.execute(sql);
                }
            }
        }
    }

    private int seedIfEmpty() throws SQLException {
        try (Connection c = pool.getConnection()) {
            try (Statement st = c.createStatement(); ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM books")) {
                rs.next();
                if (rs.getLong(1) > 0) {
                    return 0;
                }
            }
            c.setAutoCommit(false);
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO books (title, author, pub_year, description) VALUES (?, ?, ?, ?)")) {
                for (Object[] b : SeedData.BOOKS) {
                    ps.setString(1, (String) b[0]);
                    ps.setString(2, (String) b[1]);
                    ps.setInt(3, (Integer) b[2]);
                    ps.setString(4, (String) b[3]);
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            Instant now = Instant.now().truncatedTo(ChronoUnit.MILLIS);
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO comments (book_id, author, text, created_at) VALUES (?, ?, ?, ?)")) {
                for (Object[] cm : SeedData.COMMENTS) {
                    ps.setLong(1, (Integer) cm[0]);
                    ps.setString(2, (String) cm[1]);
                    ps.setString(3, (String) cm[2]);
                    Instant created = now.minus(Duration.ofMinutes((Integer) cm[3]));
                    ps.setObject(4, OffsetDateTime.ofInstant(created, ZoneOffset.UTC));
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            c.commit();
            return SeedData.BOOKS.length;
        }
    }

    @Override
    public void close() {
        pool.dispose();
    }
}
