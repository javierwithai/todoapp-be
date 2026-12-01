package com.javiermediavillavegas.todoapp.domain.authorization;

import com.javiermediavillavegas.todoapp.domain.exception.OperationNotAllowedException;
import java.util.Objects;
import org.springframework.stereotype.Component;

/** The rules about what a user may do to a user and what belongs to them (ARCHITECTURE.md, AUTHORIZATION). */
@Component
public class UserAuthorization {

    /**
     * Users may only act on themselves.
     *
     * @param requestingUserId the user performing the request
     * @param userId           the user being acted on
     * @throws OperationNotAllowedException if they are not the same user
     */
    public void requireSameUser(Long requestingUserId, Long userId) {
        Objects.requireNonNull(requestingUserId);
        Objects.requireNonNull(userId);
        if (!requestingUserId.equals(userId)) {
            throw new OperationNotAllowedException(requestingUserId, userId);
        }
    }
}
