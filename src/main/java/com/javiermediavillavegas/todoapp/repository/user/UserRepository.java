package com.javiermediavillavegas.todoapp.repository.user;

import com.javiermediavillavegas.todoapp.domain.model.NewUser;
import com.javiermediavillavegas.todoapp.domain.model.User;
import com.javiermediavillavegas.todoapp.domain.services.outports.UserPersistence;
import com.javiermediavillavegas.todoapp.repository.user.adapter.UserEntityAdapter;
import org.springframework.stereotype.Repository;

/** Saves and looks up users in MySQL, implementing the UserPersistence OUT port. */
@Repository
public class UserRepository implements UserPersistence {

    private final UserJpaRepository users;
    private final UserEntityAdapter adapter;

    public UserRepository(UserJpaRepository users, UserEntityAdapter adapter) {
        this.users = users;
        this.adapter = adapter;
    }

    @Override
    public User save(NewUser newUser) {
        return adapter.toModel(users.save(adapter.toEntity(newUser)));
    }

    @Override
    public boolean exists(Long userId) {
        return users.existsById(userId);
    }
}
