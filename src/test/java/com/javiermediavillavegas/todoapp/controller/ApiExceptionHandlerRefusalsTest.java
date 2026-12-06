package com.javiermediavillavegas.todoapp.controller;

import com.javiermediavillavegas.todoapp.domain.exception.OperationNotAllowedException;
import com.javiermediavillavegas.todoapp.domain.exception.UserNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.http.ProblemDetail;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit test (no Spring) of how {@link ApiExceptionHandler} answers a user who may not do something and a user who does
 * not exist.
 */
class ApiExceptionHandlerRefusalsTest {

    private final ApiExceptionHandler handler = new ApiExceptionHandler();

    @Test
    void answersAUserWhoIsNotAllowedWithForbidden() {
        ProblemDetail problem = handler.operationNotAllowed(new OperationNotAllowedException(7L, 8L));

        assertThat(problem.getStatus()).isEqualTo(403);
        assertThat(problem.getProperties()).containsEntry("code", "OPERATION_NOT_ALLOWED");
        assertThat(problem.getDetail()).isEqualTo("User 7 is not allowed to perform this operation for user 8.");
    }

    @Test
    void answersAUserThatDoesNotExistWithNotFound() {
        ProblemDetail problem = handler.userNotFound(new UserNotFoundException(99L));

        assertThat(problem.getStatus()).isEqualTo(404);
        assertThat(problem.getProperties()).containsEntry("code", "USER_NOT_FOUND");
        assertThat(problem.getDetail()).isEqualTo("User 99 does not exist.");
    }
}
