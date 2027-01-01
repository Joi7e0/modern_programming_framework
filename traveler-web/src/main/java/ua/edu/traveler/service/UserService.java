package ua.edu.traveler.service;

import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.edu.traveler.domain.AppUser;
import ua.edu.traveler.domain.Role;
import ua.edu.traveler.repository.AppUserRepository;
import ua.edu.traveler.service.error.BusinessRuleException;
import ua.edu.traveler.service.error.ForbiddenOperationException;
import ua.edu.traveler.service.error.NotFoundException;

@Service
@Transactional
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final AppUserRepository users;
    private final PasswordEncoder passwordEncoder;

    UserService(AppUserRepository users, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    /** Нові користувачі завжди отримують роль USER. */
    public void register(String username, String password) {
        if (users.existsByUsernameIgnoreCase(username)) {
            throw usernameTaken();
        }
        try {
            users.saveAndFlush(new AppUser(username, passwordEncoder.encode(password)));
        } catch (DataIntegrityViolationException e) {
            // той самий логін щойно зареєстрував паралельний запит
            throw usernameTaken();
        }
        log.info("Зареєстровано користувача {}", username);
    }

    @Transactional(readOnly = true)
    public List<AppUser> all() {
        return users.findAllByOrderByCreatedAtAscUsernameAsc();
    }

    public void setEnabled(UUID id, boolean enabled, Viewer admin) {
        AppUser user = findOther(id, admin);
        user.setEnabled(enabled);
        log.info("Користувача {} {} адміністратором {}", user.getUsername(), enabled ? "розблоковано" : "заблоковано", admin.id());
    }

    public void setRole(UUID id, Role role, Viewer admin) {
        AppUser user = findOther(id, admin);
        user.setRole(role);
        log.info("Роль користувача {} змінено на {} адміністратором {}", user.getUsername(), role, admin.id());
    }

    // Себе змінювати не можна, а права того, хто діє, перевіряються під блокуванням. Тому навіть коли двоє
    // адміністраторів одночасно змінюють один одного, хоча б один активний лишається.
    private AppUser findOther(UUID id, Viewer admin) {
        if (admin.owns(id)) {
            throw new BusinessRuleException("Не можна змінити роль або заблокувати власний акаунт");
        }
        if (users.lockActiveAdmins().stream().noneMatch(u -> admin.owns(u.getId()))) {
            throw new ForbiddenOperationException("Ви вже не адміністратор");
        }
        return users.findById(id).orElseThrow(() -> new NotFoundException("Користувача не знайдено"));
    }

    private static BusinessRuleException usernameTaken() {
        return new BusinessRuleException("Такий логін уже зайнято");
    }
}
