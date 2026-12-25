package ua.edu.catalog.persistence.adapter;

import ua.edu.catalog.core.model.Book;
import ua.edu.catalog.core.model.Comment;
import ua.edu.catalog.core.model.User;
import ua.edu.catalog.persistence.entity.BookEntity;
import ua.edu.catalog.persistence.entity.CommentEntity;
import ua.edu.catalog.persistence.entity.UserEntity;

/** Перетворення сутностей JPA на моделі core. Сутності не виходять за межі модуля persistence. */
final class EntityMapper {

    private EntityMapper() {
    }

    static Book toBook(BookEntity e) {
        return new Book(e.getId(), e.getTitle(), e.getAuthor(), e.getYear(), e.getDescription());
    }

    static User toUser(UserEntity e) {
        return new User(e.getId(), e.getUsername(), e.getRole());
    }

    static Comment toComment(CommentEntity e) {
        return new Comment(e.getId(), e.getBook().getId(), e.getBook().getTitle(),
                e.getUser().getId(), e.getUser().getUsername(), e.getText(), e.getCreatedAt());
    }
}
