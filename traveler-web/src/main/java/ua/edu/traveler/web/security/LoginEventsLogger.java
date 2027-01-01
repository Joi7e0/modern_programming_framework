package ua.edu.traveler.web.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.event.AbstractAuthenticationFailureEvent;
import org.springframework.security.authentication.event.InteractiveAuthenticationSuccessEvent;
import org.springframework.security.authentication.event.LogoutSuccessEvent;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.WebAuthenticationDetails;
import org.springframework.stereotype.Component;

@Component
class LoginEventsLogger {

    private static final Logger log = LoggerFactory.getLogger(LoginEventsLogger.class);

    private final LoginAttempts attempts;

    LoginEventsLogger(LoginAttempts attempts) {
        this.attempts = attempts;
    }

    @EventListener
    void onSuccess(InteractiveAuthenticationSuccessEvent event) {
        attempts.succeeded(event.getAuthentication().getName(), ip(event.getAuthentication()));
        log.info("Вхід: {}", event.getAuthentication().getName());
    }

    // введений логін не пишемо: туди часто помилково вводять пароль
    @EventListener
    void onFailure(AbstractAuthenticationFailureEvent event) {
        log.warn("Невдалий вхід: {}", event.getException().getClass().getSimpleName());
        if (event.getException() instanceof BadCredentialsException) {
            attempts.failed(event.getAuthentication().getName(), ip(event.getAuthentication()));
        }
    }

    @EventListener
    void onLogout(LogoutSuccessEvent event) {
        log.info("Вихід: {}", event.getAuthentication().getName());
    }

    private static String ip(Authentication authentication) {
        return authentication.getDetails() instanceof WebAuthenticationDetails details ? details.getRemoteAddress() : "";
    }
}
