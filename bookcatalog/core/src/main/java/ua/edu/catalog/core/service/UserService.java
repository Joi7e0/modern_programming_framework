package ua.edu.catalog.core.service;

import ua.edu.catalog.core.error.NotFoundException;
import ua.edu.catalog.core.error.ValidationException;
import ua.edu.catalog.core.model.User;
import ua.edu.catalog.core.port.UserRepositoryPort;

import java.util.List;
import java.util.Objects;

/** Сценарії роботи з користувачами (лаба 8): список і пошук за id. */
public class UserService {

    private final UserRepositoryPort users;

    public UserService(UserRepositoryPort users) {
        this.users = Objects.requireNonNull(users, "users");
    }

    public List<User> findAll() {
        return users.findAll();
    }

    public User findById(long id) {
        if (id <= 0) {
            throw new ValidationException("user id must be a positive number");
        }
        return users.findById(id)
                .orElseThrow(() -> new NotFoundException("User " + id + " not found"));
    }
}
