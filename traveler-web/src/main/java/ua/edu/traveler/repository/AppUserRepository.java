package ua.edu.traveler.repository;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import ua.edu.traveler.domain.AppUser;

public interface AppUserRepository extends JpaRepository<AppUser, UUID> {

    Optional<AppUser> findByUsernameIgnoreCase(String username);

    boolean existsByUsernameIgnoreCase(String username);

    List<AppUser> findAllByOrderByCreatedAtAscUsernameAsc();

    long countByEnabledFalse();

    /** SELECT ... FOR UPDATE: зміни акаунтів адміністраторами виконуються по черзі. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from AppUser u where u.role = ua.edu.traveler.domain.Role.ADMIN and u.enabled = true order by u.id")
    List<AppUser> lockActiveAdmins();
}
