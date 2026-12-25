package ua.edu.catalog.core.port;

/**
 * Вихідний порт (лаба 9): хешування пароля перед збереженням.
 * Реалізація - у web (BCryptPasswordEncoder Spring Security), тому core не залежить від Spring.
 */
@FunctionalInterface
public interface PasswordHasher {

    String hash(String rawPassword);
}
