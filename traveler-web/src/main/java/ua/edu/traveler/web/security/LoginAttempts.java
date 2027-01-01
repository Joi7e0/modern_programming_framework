package ua.edu.traveler.web.security;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Рахує невдалі входи. Ключ - логін разом з IP-адресою, тому сторонній не може заблокувати чужий акаунт.
 * Дані лежать у пам'яті: після перезапуску лічильники порожні.
 */
public class LoginAttempts {

    static final int MAX_FAILURES = 5;
    static final Duration PAUSE = Duration.ofMinutes(5);
    private static final int MAX_USERNAME = 30;
    private static final int CLEANUP_SIZE = 10_000;

    private record Failures(int count, Instant last) {
    }

    private final Map<String, Failures> failures = new ConcurrentHashMap<>();
    private final Clock clock;

    public LoginAttempts(Clock clock) {
        this.clock = clock;
    }

    public boolean isBlocked(String username, String ip) {
        Failures f = failures.get(key(username, ip));
        return f != null && f.count() >= MAX_FAILURES && !expired(f);
    }

    void failed(String username, String ip) {
        if (failures.size() >= CLEANUP_SIZE) {
            failures.values().removeIf(this::expired);
        }
        failures.merge(key(username, ip), new Failures(1, clock.instant()),
                (old, one) -> expired(old) ? one : new Failures(old.count() + 1, one.last()));
    }

    void succeeded(String username, String ip) {
        failures.remove(key(username, ip));
    }

    private boolean expired(Failures f) {
        return f.last().plus(PAUSE).isBefore(clock.instant());
    }

    // довших логінів не буває, тож їх обрізаємо, щоб не тримати в пам'яті зайве
    private static String key(String username, String ip) {
        // Spring Security теж відкидає пробіли по краях логіна
        String name = username == null ? "" : username.strip();
        return name.substring(0, Math.min(name.length(), MAX_USERNAME)).toLowerCase(Locale.ROOT) + '|' + ip;
    }
}
