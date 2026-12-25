package ua.edu.catalog.core.service;

import org.junit.jupiter.api.Test;
import ua.edu.catalog.core.error.BusinessRuleException;
import ua.edu.catalog.core.error.NotFoundException;
import ua.edu.catalog.core.error.ValidationException;
import ua.edu.catalog.core.model.User;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserServiceTest {

    private final InMemoryPorts.Users data = new InMemoryPorts.Users()
            .with(new User(1, "olena", "USER"))
            .with(new User(2, "maksym", "ADMIN"));
    private final UserService service = new UserService(data, raw -> "hash:" + raw);

    @Test
    void findsUsers() {
        assertEquals(2, service.findAll().size());
        assertEquals("maksym", service.findById(2).username());
        assertEquals("ADMIN", service.findByUsername("maksym").role());
        assertTrue(service.findAccount("olena").isPresent());
        assertTrue(service.findAccount("nobody").isEmpty());
    }

    @Test
    void unknownUserIsNotFound() {
        assertThrows(NotFoundException.class, () -> service.findById(9));
        assertThrows(NotFoundException.class, () -> service.findByUsername("nobody"));
        assertThrows(ValidationException.class, () -> service.findById(0));
    }

    @Test
    void registersUserWithHashedPasswordAndRoleUser() {
        User u = service.register("  ivan.p ", "secret123");
        assertEquals("ivan.p", u.username());
        assertEquals(UserService.ROLE_USER, u.role());
        assertEquals("hash:secret123", data.hashes.get("ivan.p"));
    }

    @Test
    void rejectsInvalidOrTakenUsername() {
        assertThrows(ValidationException.class, () -> service.register("ab", "secret123"));
        assertThrows(ValidationException.class, () -> service.register("Іван", "secret123"));
        assertThrows(ValidationException.class, () -> service.register("ivan", "123"));
        assertThrows(ValidationException.class, () -> service.register("ivan", "x".repeat(73)));
        assertThrows(BusinessRuleException.class, () -> service.register("olena", "secret123"));
    }
}
