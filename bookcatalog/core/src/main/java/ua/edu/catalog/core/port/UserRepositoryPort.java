package ua.edu.catalog.core.port;

import ua.edu.catalog.core.model.User;
import ua.edu.catalog.core.model.UserAccount;

import java.util.List;
import java.util.Optional;

/** Вихідний порт для користувачів. Реалізація - у модулі persistence (JPA). */
public interface UserRepositoryPort {

    /** Усі користувачі за username. */
    List<User> findAll();

    Optional<User> findById(long id);

    /** Лаба 9: обліковий запис з хешем пароля - для входу (UserDetailsService). */
    Optional<UserAccount> findAccountByUsername(String username);

    boolean existsByUsername(String username);

    /** Лаба 9: зберігає нового користувача; passwordHash - вже захешований пароль. */
    User save(String username, String passwordHash, String role);
}
