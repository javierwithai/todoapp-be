package com.javiermediavillavegas.todoapp.repository.user.adapter;

import com.javiermediavillavegas.todoapp.domain.model.NewUser;
import com.javiermediavillavegas.todoapp.domain.model.User;
import com.javiermediavillavegas.todoapp.repository.user.entity.UserEntity;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import org.springframework.stereotype.Component;

/** Maps between the user repository's JPA entity and the domain's user models. */
@Component
public class UserEntityAdapter {

    /**
     * The creation date is truncated to microseconds, the precision of the creation_date column, so the user returned
     * right after saving equals the same user read back later.
     */
    public UserEntity toEntity(NewUser newUser) {
        return new UserEntity(newUser.name(), newUser.surname(), newUser.creationDate().truncatedTo(ChronoUnit.MICROS));
    }

    public User toModel(UserEntity entity) {
        Long id = Objects.requireNonNull(entity.getId(), "A saved entity has an id");
        return new User(id, entity.getName(), entity.getSurname(), entity.getCreationDate());
    }
}
