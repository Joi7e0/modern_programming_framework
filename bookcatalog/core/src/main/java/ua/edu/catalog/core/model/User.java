package ua.edu.catalog.core.model;

import java.util.Objects;

/** Користувач каталогу (лаба 8). Пароль домену не потрібен, тому він лишається лише в БД. */
public record User(long id, String username, String role) {
    public User {
        Objects.requireNonNull(username, "username");
        Objects.requireNonNull(role, "role");
    }
}
