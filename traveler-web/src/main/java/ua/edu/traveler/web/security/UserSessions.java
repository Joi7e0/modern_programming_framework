package ua.edu.traveler.web.security;

import java.util.UUID;
import org.springframework.security.core.session.SessionInformation;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.stereotype.Component;

/** Завершує відкриті сесії користувача, щоб блокування і зміна ролі діяли одразу. */
@Component
public class UserSessions {

    private final SessionRegistry registry;

    UserSessions(SessionRegistry registry) {
        this.registry = registry;
    }

    public void expireAll(UUID userId) {
        registry.getAllPrincipals().stream()
                .filter(p -> p instanceof AppUserPrincipal user && user.getId().equals(userId))
                .flatMap(p -> registry.getAllSessions(p, false).stream())
                .forEach(SessionInformation::expireNow);
    }
}
