package com.javiermediavillavegas.todoapp.controller;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.javiermediavillavegas.todoapp.domain.exception.TaskNotFoundException;
import com.javiermediavillavegas.todoapp.domain.exception.TaskNotOwnedException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Isolated;
import org.slf4j.LoggerFactory;
import org.springframework.http.ProblemDetail;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit test (no Spring) of how {@link ApiExceptionHandler} answers a task that does not exist and a task that belongs
 * to another user. Both get the same response on purpose, so that nobody can tell whether a task exists for someone
 * else; only the log keeps the difference.
 *
 * <p>Isolated: it captures the log of a logger that is global to the JVM, and a Spring test starting at the same time
 * can reinitialize logging and detach the capture.
 */
@Isolated
class ApiExceptionHandlerTaskNotFoundTest {

    private final ApiExceptionHandler handler = new ApiExceptionHandler();
    private final Logger handlerLogger = (Logger) LoggerFactory.getLogger(ApiExceptionHandler.class);
    private final ListAppender<ILoggingEvent> logged = new ListAppender<>();

    @BeforeEach
    void captureTheLog() {
        logged.start();
        handlerLogger.addAppender(logged);
    }

    @AfterEach
    void stopCapturingTheLog() {
        handlerLogger.detachAppender(logged);
    }

    @Test
    void answersATaskThatDoesNotExistWithNotFound() {
        ProblemDetail problem = handler.taskNotFound(new TaskNotFoundException(404L));

        assertThat(problem.getStatus()).isEqualTo(404);
        assertThat(problem.getProperties()).containsEntry("code", "TASK_NOT_FOUND");
        assertThat(problem.getDetail()).isEqualTo("Task 404 does not exist.");
    }

    @Test
    void answersATaskOfAnotherUserWithTheSameNotFound() {
        ProblemDetail problem = handler.taskNotOwned(new TaskNotOwnedException(12L, 7L));

        assertThat(problem.getStatus()).isEqualTo(404);
        assertThat(problem.getProperties()).containsEntry("code", "TASK_NOT_FOUND");
        assertThat(problem.getDetail()).isEqualTo("Task 12 does not exist.");
    }

    @Test
    void givesTheSameResponseForAMissingTaskAndForATaskOfAnotherUser() {
        ProblemDetail ofAnotherUser = handler.taskNotOwned(new TaskNotOwnedException(12L, 7L));
        ProblemDetail missing = handler.taskNotFound(new TaskNotFoundException(12L));

        assertThat(ofAnotherUser).isEqualTo(missing);
    }

    @Test
    void logsAWarningWithTheIdsWhenATaskBelongsToAnotherUser() {
        handler.taskNotOwned(new TaskNotOwnedException(12L, 7L));

        assertThat(logged.list).singleElement().satisfies(event -> {
            assertThat(event.getLevel()).isEqualTo(Level.WARN);
            assertThat(event.getFormattedMessage()).isEqualTo("User 7 asked for task 12, which belongs to another user");
        });
    }

    @Test
    void logsNothingWhenATaskDoesNotExist() {
        handler.taskNotFound(new TaskNotFoundException(404L));

        assertThat(logged.list).isEmpty();
    }
}
