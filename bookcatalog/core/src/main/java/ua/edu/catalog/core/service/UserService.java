package ua.edu.catalog.core.service;

import ua.edu.catalog.core.error.BusinessRuleException;
import ua.edu.catalog.core.error.NotFoundException;
import ua.edu.catalog.core.error.ValidationException;
import ua.edu.catalog.core.model.User;
import ua.edu.catalog.core.model.UserAccount;
import ua.edu.catalog.core.port.PasswordHasher;
import ua.edu.catalog.core.port.UserRepositoryPort;

import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;

/** Сценарії роботи з користувачами: список, пошук, реєстрація (лаба 9). */
public class UserService {

    public static final String ROLE_USER = "USER";
    public static final String ROLE_ADMIN = "ADMIN";
    public static final int USERNAME_MIN = 3;
    public static final int USERNAME_MAX = 50;
    public static final int PASSWORD_MIN = 6;
    /** BCrypt враховує лише перші 72 байти пароля. */
    public static final int PASSWORD_MAX = 72;
    public static final String USERNAME_PATTERN = "[A-Za-z0-9._-]+";

    private static final Pattern USERNAME = Pattern.compile(USERNAME_PATTERN);

    private final UserRepositoryPort users;
    private final PasswordHasher hasher;

    public UserService(UserRepositoryPort users, PasswordHasher hasher) {
        this.users = Objects.requireNonNull(users, "users");
        this.hasher = Objects.requireNonNull(hasher, "hasher");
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

    /** Поточний користувач за іменем із Spring Security (principal.name). */
    public User findByUsername(String username) {
        return users.findAccountByUsername(username)
                .map(a -> new User(a.id(), a.username(), a.role()))
                .orElseThrow(() -> new NotFoundException("User " + username + " not found"));
    }

    /** Обліковий запис для входу; порожньо, якщо такого користувача немає. */
    public Optional<UserAccount> findAccount(String username) {
        return username == null ? Optional.empty() : users.findAccountByUsername(username.strip());
    }

    /**
     * Реєстрація: перевірка імені та пароля, хешування пароля, роль USER за замовчуванням.
     * @throws BusinessRuleException ім'я вже зайняте
     */
    @Transactional
    public User register(String username, String rawPassword) {
        String name = username == null ? "" : username.strip();
        if (name.length() < USERNAME_MIN || name.length() > USERNAME_MAX) {
            throw new ValidationException("username must be " + USERNAME_MIN + "-" + USERNAME_MAX + " characters");
        }
        if (!USERNAME.matcher(name).matches()) {
            throw new ValidationException("username may contain only latin letters, digits, '.', '_' and '-'");
        }
        if (rawPassword == null || rawPassword.length() < PASSWORD_MIN || rawPassword.length() > PASSWORD_MAX) {
            throw new ValidationException("password must be " + PASSWORD_MIN + "-" + PASSWORD_MAX + " characters");
        }
        if (users.existsByUsername(name)) {
            throw new BusinessRuleException("username '" + name + "' is already taken");
        }
        return users.save(name, hasher.hash(rawPassword), ROLE_USER);
    }
}
