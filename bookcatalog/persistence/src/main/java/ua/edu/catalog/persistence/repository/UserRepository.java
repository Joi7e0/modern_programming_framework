package ua.edu.catalog.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ua.edu.catalog.persistence.entity.UserEntity;

/** Spring Data: CRUD для користувачів. */
public interface UserRepository extends JpaRepository<UserEntity, Long> {
}
