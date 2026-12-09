package com.javiermediavillavegas.todoapp.controller;

import com.javiermediavillavegas.todoapp.domain.exception.IllegalStateTransitionException;
import com.javiermediavillavegas.todoapp.domain.model.TaskState;
import org.junit.jupiter.api.Test;
import org.springframework.http.ProblemDetail;

import static org.assertj.core.api.Assertions.assertThat;

/** Unit test (no Spring) of how {@link ApiExceptionHandler} answers a state change that is not allowed. */
class ApiExceptionHandlerIllegalStateTransitionTest {

    private final ApiExceptionHandler handler = new ApiExceptionHandler();

    @Test
    void answersAStateChangeThatIsNotAllowedWithAConflict() {
        Long taskId = 12L;

        ProblemDetail problem = handler.illegalStateTransition(
                new IllegalStateTransitionException(taskId, TaskState.COMPLETED, TaskState.PENDING));

        assertThat(problem.getStatus()).isEqualTo(409);
        assertThat(problem.getProperties()).containsEntry("code", "ILLEGAL_STATE_TRANSITION");
        assertThat(problem.getDetail()).isEqualTo("Task 12 cannot change from COMPLETED to PENDING.");
    }
}
