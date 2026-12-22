package ua.edu.catalog.core.service;

import ua.edu.catalog.core.model.Book;
import ua.edu.catalog.core.model.Comment;
import ua.edu.catalog.core.model.User;
import ua.edu.catalog.core.page.Page;
import ua.edu.catalog.core.page.PageRequest;
import ua.edu.catalog.core.port.CatalogRepositoryPort;
import ua.edu.catalog.core.port.CommentRepositoryPort;
import ua.edu.catalog.core.port.UserRepositoryPort;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/** Прості реалізації портів у пам'яті: тести core не потребують БД. */
final class InMemoryPorts {

    static class Catalog implements CatalogRepositoryPort {
        final Map<Long, Book> books = new TreeMap<>();

        Catalog with(Book book) {
            books.put(book.id(), book);
            return this;
        }

        @Override
        public Page<Book> search(String query, PageRequest request) {
            List<Book> all = new ArrayList<>(books.values());
            return Page.of(all, request, all.size());
        }

        @Override
        public Optional<Book> findById(long id) {
            return Optional.ofNullable(books.get(id));
        }

        @Override
        public Book save(String title, String author, int year, String description) {
            long id = books.keySet().stream().mapToLong(Long::longValue).max().orElse(0) + 1;
            Book b = new Book(id, title, author, year, description);
            books.put(id, b);
            return b;
        }

        @Override
        public boolean deleteById(long id) {
            return books.remove(id) != null;
        }
    }

    static class Users implements UserRepositoryPort {
        final Map<Long, User> data = new TreeMap<>();

        Users with(User user) {
            data.put(user.id(), user);
            return this;
        }

        @Override
        public List<User> findAll() {
            return List.copyOf(data.values());
        }

        @Override
        public Optional<User> findById(long id) {
            return Optional.ofNullable(data.get(id));
        }
    }

    static class Comments implements CommentRepositoryPort {
        final Map<Long, Comment> data = new TreeMap<>();
        final Catalog catalog;
        final Users users;
        long seq = 0;

        Comments(Catalog catalog, Users users) {
            this.catalog = catalog;
            this.users = users;
        }

        @Override
        public List<Comment> findByBookId(long bookId) {
            return data.values().stream()
                    .filter(c -> c.bookId() == bookId)
                    .sorted(Comparator.comparing(Comment::createdAt).reversed())
                    .toList();
        }

        @Override
        public List<Comment> findByUserId(long userId) {
            return data.values().stream()
                    .filter(c -> c.userId() == userId)
                    .sorted(Comparator.comparing(Comment::createdAt).reversed())
                    .toList();
        }

        @Override
        public Optional<Comment> findById(long id) {
            return Optional.ofNullable(data.get(id));
        }

        @Override
        public Comment save(long bookId, long userId, String text, Instant createdAt) {
            String title = catalog.books.get(bookId).title();
            String username = users.data.get(userId).username();
            Comment c = new Comment(++seq, bookId, title, userId, username, text, createdAt);
            data.put(c.id(), c);
            return c;
        }

        @Override
        public boolean deleteById(long id) {
            return data.remove(id) != null;
        }
    }
}
