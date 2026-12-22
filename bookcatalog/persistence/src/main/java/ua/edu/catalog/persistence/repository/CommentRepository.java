package ua.edu.catalog.persistence.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import ua.edu.catalog.persistence.entity.CommentEntity;

import java.util.List;

/**
 * Spring Data: CRUD для відгуків. @EntityGraph підтягує книгу і користувача одним запитом (JOIN),
 * без окремого SELECT на кожен відгук (проблема N+1 при LAZY-зв'язках).
 */
public interface CommentRepository extends JpaRepository<CommentEntity, Long> {

    @EntityGraph(attributePaths = {"book", "user"})
    List<CommentEntity> findByUserId(Long userId);

    @EntityGraph(attributePaths = {"book", "user"})
    List<CommentEntity> findByBookId(Long bookId);
}
