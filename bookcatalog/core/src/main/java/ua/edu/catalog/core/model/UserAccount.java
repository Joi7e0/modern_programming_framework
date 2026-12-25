package ua.edu.catalog.core.model;

import java.util.Objects;

/**
 * Обліковий запис для входу (лаба 9): ім'я, хеш пароля і роль.
 * Використовується лише під час автентифікації; на сторінки потрапляє User без пароля.
 */
public record UserAccount(long id, String username, String passwordHash, String role) {
    public UserAccount {
        Objects.requireNonNull(username, "username");
        Objects.requireNonNull(passwordHash, "passwordHash");
        Objects.requireNonNull(role, "role");
    }
}
