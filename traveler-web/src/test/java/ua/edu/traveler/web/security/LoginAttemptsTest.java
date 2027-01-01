package ua.edu.traveler.web.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class LoginAttemptsTest {

    private Instant now = Instant.parse("2027-01-01T10:00:00Z");
    private final LoginAttempts attempts = new LoginAttempts(new Clock() {
        @Override public ZoneOffset getZone() { return ZoneOffset.UTC; }
        @Override public Clock withZone(java.time.ZoneId zone) { return this; }
        @Override public Instant instant() { return now; }
    });

    @Test
    void pauseConcernsOneLoginAndAddressAndEnds() {
        fail(LoginAttempts.MAX_FAILURES);

        assertThat(attempts.isBlocked("OLENA ", "10.0.0.1")).isTrue();
        assertThat(attempts.isBlocked("olena", "10.0.0.2")).isFalse();
        assertThat(attempts.isBlocked("mandriv", "10.0.0.1")).isFalse();

        now = now.plus(LoginAttempts.PAUSE).plus(Duration.ofSeconds(1));
        assertThat(attempts.isBlocked("olena", "10.0.0.1")).isFalse();
    }

    @Test
    void successResetsCounter() {
        fail(LoginAttempts.MAX_FAILURES - 1);
        attempts.succeeded("olena", "10.0.0.1");
        fail(1);
        assertThat(attempts.isBlocked("olena", "10.0.0.1")).isFalse();
    }

    private void fail(int times) {
        for (int i = 0; i < times; i++) {
            attempts.failed("olena", "10.0.0.1");
        }
    }
}
