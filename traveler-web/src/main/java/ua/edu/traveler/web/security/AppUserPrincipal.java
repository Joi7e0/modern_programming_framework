package ua.edu.traveler.web.security;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.security.core.CredentialsContainer;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import ua.edu.traveler.domain.AppUser;
import ua.edu.traveler.domain.Role;
import ua.edu.traveler.service.Viewer;

/** Користувач у сесії Spring Security. Рівність за id потрібна реєстру сесій. */
public final class AppUserPrincipal implements UserDetails, CredentialsContainer {

    private final UUID id;
    private final String username;
    private final Role role;
    private final boolean enabled;
    private String passwordHash;

    public AppUserPrincipal(AppUser user) {
        this.id = user.getId();
        this.username = user.getUsername();
        this.role = user.getRole();
        this.enabled = user.isEnabled();
        this.passwordHash = user.getPasswordHash();
    }

    public UUID getId() {
        return id;
    }

    /** null - гість (principal ще немає). */
    public static Viewer viewer(AppUserPrincipal principal) {
        return principal == null ? Viewer.GUEST : new Viewer(principal.id, principal.role == Role.ADMIN);
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role));
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }

    /** Після входу хеш пароля в сесії не потрібен. */
    @Override
    public void eraseCredentials() {
        passwordHash = null;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof AppUserPrincipal other && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
