package ua.edu.catalog.persistence.adapter;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ua.edu.catalog.core.model.Comment;
import ua.edu.catalog.core.port.CommentRepositoryPort;
import ua.edu.catalog.persistence.entity.BookEntity;
import ua.edu.catalog.persistence.entity.CommentEntity;
import ua.edu.catalog.persistence.entity.UserEntity;
import ua.edu.catalog.persistence.repository.BookRepository;
import ua.edu.catalog.persistence.repository.CommentRepository;
import ua.edu.catalog.persistence.repository.UserRepository;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

/** Реалізація порту відгуків на Spring Data JPA. */
@Component
@Transactional(readOnly = true)
public class CommentJpaAdapter implements CommentRepositoryPort {

    /** Найновіші першими; за однакового часу - більший id першим. */
    private static final Comparator<CommentEntity> NEWEST_FIRST = Comparator
            .comparing(CommentEntity::getCreatedAt).thenComparing(CommentEntity::getId).reversed();

    private final CommentRepository comments;
    private final BookRepository books;
    private final UserRepository users;

    public CommentJpaAdapter(CommentRepository comments, BookRepository books, UserRepository users) {
        this.comments = comments;
        this.books = books;
        this.users = users;
    }

    @Override
    public List<Comment> findByBookId(long bookId) {
        return comments.findByBookId(bookId).stream().sorted(NEWEST_FIRST).map(EntityMapper::toComment).toList();
    }

    @Override
    public List<Comment> findByUserId(long userId) {
        return comments.findByUserId(userId).stream().sorted(NEWEST_FIRST).map(EntityMapper::toComment).toList();
    }

    @Override
    public Optional<Comment> findById(long id) {
        return comments.findById(id).map(EntityMapper::toComment);
    }

    @Override
    @Transactional
    public Comment save(long bookId, long userId, String text, Instant createdAt) {
        BookEntity book = books.findById(bookId)
                .orElseThrow(() -> new NoSuchElementException("Book " + bookId + " not found"));
        UserEntity user = users.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("User " + userId + " not found"));
        CommentEntity comment = new CommentEntity(text, createdAt);
        book.addComment(comment);
        user.addComment(comment);
        return EntityMapper.toComment(comments.save(comment));
    }

    /** Лаба 10: видаляє відгук, лише якщо він належить вказаній книзі. */
    @Override
    @Transactional
    public boolean delete(long bookId, long commentId) {
        Optional<CommentEntity> comment = comments.findById(commentId)
                .filter(c -> c.getBook().getId() == bookId);
        comment.ifPresent(comments::delete);
        return comment.isPresent();
    }
}
