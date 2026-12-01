package com.javiermediavillavegas.todoapp.repository.user.adapter;

import com.javiermediavillavegas.todoapp.domain.model.NewUser;
import com.javiermediavillavegas.todoapp.domain.model.User;
import com.javiermediavillavegas.todoapp.repository.user.entity.UserEntity;
import java.time.temporal.ChronoUnit;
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
        return new User(entity.getId(), entity.getName(), entity.getSurname(), entity.getCreationDate());
    }
}
