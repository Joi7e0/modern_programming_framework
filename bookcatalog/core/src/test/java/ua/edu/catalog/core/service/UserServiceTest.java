package ua.edu.catalog.core.service;

import org.junit.jupiter.api.Test;
import ua.edu.catalog.core.error.NotFoundException;
import ua.edu.catalog.core.error.ValidationException;
import ua.edu.catalog.core.model.User;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class UserServiceTest {

    private final UserService service = new UserService(new InMemoryPorts.Users()
            .with(new User(1, "olena", "USER"))
            .with(new User(2, "maksym", "ADMIN")));

    @Test
    void findsUsers() {
        assertEquals(2, service.findAll().size());
        assertEquals("maksym", service.findById(2).username());
    }

    @Test
    void unknownUserIsNotFound() {
        assertThrows(NotFoundException.class, () -> service.findById(9));
        assertThrows(ValidationException.class, () -> service.findById(0));
    }
}
