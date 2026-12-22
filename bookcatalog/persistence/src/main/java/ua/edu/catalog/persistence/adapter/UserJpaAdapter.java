package ua.edu.catalog.persistence.adapter;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ua.edu.catalog.core.model.User;
import ua.edu.catalog.core.port.UserRepositoryPort;
import ua.edu.catalog.persistence.repository.UserRepository;

import java.util.List;
import java.util.Optional;

/** Реалізація порту користувачів на Spring Data JPA. */
@Component
@Transactional(readOnly = true)
public class UserJpaAdapter implements UserRepositoryPort {

    private final UserRepository users;

    public UserJpaAdapter(UserRepository users) {
        this.users = users;
    }

    @Override
    public List<User> findAll() {
        return users.findAll(Sort.by("username")).stream().map(EntityMapper::toUser).toList();
    }

    @Override
    public Optional<User> findById(long id) {
        return users.findById(id).map(EntityMapper::toUser);
    }
}
