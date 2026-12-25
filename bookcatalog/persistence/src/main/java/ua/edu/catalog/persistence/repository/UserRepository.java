package ua.edu.catalog.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ua.edu.catalog.persistence.entity.UserEntity;

import java.util.Optional;

/** Spring Data: CRUD для користувачів. */
public interface UserRepository extends JpaRepository<UserEntity, Long> {

    /** Лаба 9: пошук за логіном для входу (UserDetailsService). */
    Optional<UserEntity> findByUsername(String username);

    boolean existsByUsername(String username);
}
