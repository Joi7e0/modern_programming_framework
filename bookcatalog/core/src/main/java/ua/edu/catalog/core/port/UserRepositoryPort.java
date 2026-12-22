package ua.edu.catalog.core.port;

import ua.edu.catalog.core.model.User;

import java.util.List;
import java.util.Optional;

/** Вихідний порт для користувачів (лаба 8). Реалізація - у модулі persistence (JPA). */
public interface UserRepositoryPort {

    /** Усі користувачі за username. */
    List<User> findAll();

    Optional<User> findById(long id);
}
