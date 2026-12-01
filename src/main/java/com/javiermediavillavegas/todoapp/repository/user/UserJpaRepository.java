package com.javiermediavillavegas.todoapp.repository.user;

import com.javiermediavillavegas.todoapp.repository.user.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data access to the users table. Used only inside the user repository. */
public interface UserJpaRepository extends JpaRepository<UserEntity, Long> {
}
