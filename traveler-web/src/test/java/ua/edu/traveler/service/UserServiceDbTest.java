package ua.edu.traveler.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import ua.edu.traveler.domain.AppUser;
import ua.edu.traveler.domain.Role;
import ua.edu.traveler.repository.AppUserRepository;
import ua.edu.traveler.service.error.ForbiddenOperationException;

/** Двоє адміністраторів одночасно знімають роль один в одного: успішна лише одна зміна. */
@SpringBootTest
@ActiveProfiles("test")
class UserServiceDbTest {

    @Autowired UserService service;
    @Autowired AppUserRepository users;

    private UUID first;
    private UUID second;

    @BeforeEach
    void createAdmins() {
        first = admin("race_admin_1");
        second = admin("race_admin_2");
    }

    @AfterEach
    void removeAdmins() {
        users.deleteAllById(List.of(first, second));
    }

    @Test
    void oneAdminAlwaysRemains() throws Exception {
        try (var pool = Executors.newFixedThreadPool(2)) {
            for (int i = 0; i < 20; i++) {
                List<Callable<Void>> actions = List.of(demote(second, first), demote(first, second));
                int refused = 0;
                for (Future<Void> result : pool.invokeAll(actions)) {
                    try {
                        result.get();
                    } catch (ExecutionException e) {
                        assertThat(e.getCause()).isInstanceOf(ForbiddenOperationException.class);
                        refused++;
                    }
                }
                assertThat(refused).isEqualTo(1);
                restoreRoles();
            }
        }
    }

    private Callable<Void> demote(UUID target, UUID actor) {
        return () -> {
            service.setRole(target, Role.USER, new Viewer(actor, true));
            return null;
        };
    }

    private void restoreRoles() {
        List<AppUser> both = new ArrayList<>(users.findAllById(List.of(first, second)));
        assertThat(both).filteredOn(u -> u.getRole() == Role.ADMIN).hasSize(1);
        both.forEach(u -> u.setRole(Role.ADMIN));
        users.saveAll(both);
    }

    private UUID admin(String name) {
        AppUser user = new AppUser(name, "hash");
        user.setRole(Role.ADMIN);
        return users.save(user).getId();
    }
}
