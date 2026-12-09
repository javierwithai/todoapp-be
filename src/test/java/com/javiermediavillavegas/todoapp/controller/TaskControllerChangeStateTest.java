package com.javiermediavillavegas.todoapp.controller;

import com.javiermediavillavegas.todoapp.controller.adapter.TaskAdapter;
import com.javiermediavillavegas.todoapp.controller.validator.ChangeTaskStateRequestValidator;
import com.javiermediavillavegas.todoapp.controller.validator.CreateTaskRequestValidator;
import com.javiermediavillavegas.todoapp.domain.exception.IllegalStateTransitionException;
import com.javiermediavillavegas.todoapp.domain.exception.OperationNotAllowedException;
import com.javiermediavillavegas.todoapp.domain.exception.TaskNotFoundException;
import com.javiermediavillavegas.todoapp.domain.exception.TaskNotOwnedException;
import com.javiermediavillavegas.todoapp.domain.exception.UserNotFoundException;
import com.javiermediavillavegas.todoapp.domain.model.Task;
import com.javiermediavillavegas.todoapp.domain.model.TaskState;
import com.javiermediavillavegas.todoapp.domain.services.inports.ChangeTaskState;
import com.javiermediavillavegas.todoapp.domain.services.inports.CreateTask;
import com.javiermediavillavegas.todoapp.domain.services.inports.ListTasks;
import com.javiermediavillavegas.todoapp.domain.services.inports.RetrieveTask;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Slice test of {@code PATCH /v1/users/{userId}/tasks/{taskId}}, with the {@link ChangeTaskState} IN port mocked. Its
 * tests run one after another because they share that mock: in parallel, one test's stubbing would answer another's
 * request.
 */
@WebMvcTest(TaskController.class)
@Import({CreateTaskRequestValidator.class, ChangeTaskStateRequestValidator.class, TaskAdapter.class})
@Execution(ExecutionMode.SAME_THREAD)
class TaskControllerChangeStateTest {

    private static final String COMPLETE = """
            { "state": "COMPLETED" }
            """;

    private final Long taskId = 12L;

    @Autowired
    private MockMvcTester mvc;

    @MockitoBean
    private CreateTask createTask;

    @MockitoBean
    private RetrieveTask retrieveTask;

    @MockitoBean
    private ListTasks listTasks;

    @MockitoBean
    private ChangeTaskState changeTaskState;

    @Test
    void changesTheStateAndReturnsTheTask() {
        when(changeTaskState.change(new ChangeTaskState.Input(7L, 7L, taskId, TaskState.COMPLETED)))
                .thenReturn(new Task(taskId, 7L, "Buy milk", "Get milk", TaskState.COMPLETED,
                        Instant.parse("2026-12-01T09:30:00Z"), Instant.parse("2026-12-09T10:00:00Z")));

        MvcTestResult result = change("7", "7", "12", COMPLETE);

        assertThat(result)
                .hasStatus(200)
                .hasContentType(MediaType.APPLICATION_JSON)
                .doesNotContainHeader("Location")
                .bodyJson().isStrictlyEqualTo("""
                        {
                          "id": 12,
                          "userId": 7,
                          "title": "Buy milk",
                          "description": "Get milk",
                          "state": "COMPLETED",
                          "creationDate": "2026-12-01T09:30:00Z",
                          "completionDate": "2026-12-09T10:00:00Z"
                        }
                        """);
    }

    @Test
    void reportsAMissingRequestingUserHeader() {
        MvcTestResult result = mvc.patch().uri("/v1/users/7/tasks/12")
                .contentType(MediaType.APPLICATION_JSON).content(COMPLETE).exchange();

        assertThatItIsInvalid(result, "Requesting-User-Id", "REQUIRED", "Header is required.");
    }

    @Test
    void reportsARequestingUserThatIsNotANumber() {
        MvcTestResult result = change("abc", "7", "12", COMPLETE);

        assertThatItIsInvalid(result, "Requesting-User-Id", "INVALID", "Must be a number.");
    }

    @Test
    void reportsAUserIdInThePathThatIsNotANumber() {
        MvcTestResult result = change("7", "abc", "12", COMPLETE);

        assertThatItIsInvalid(result, "userId", "INVALID", "Must be a number.");
    }

    @Test
    void reportsATaskIdInThePathThatIsNotANumber() {
        MvcTestResult result = change("7", "7", "abc", COMPLETE);

        assertThatItIsInvalid(result, "taskId", "INVALID", "Must be a number.");
    }

    @Test
    void reportsAMissingBody() {
        MvcTestResult result = mvc.patch().uri("/v1/users/7/tasks/12")
                .header("Requesting-User-Id", "7").contentType(MediaType.APPLICATION_JSON).exchange();

        assertThatItIsInvalid(result, "<body>", "REQUIRED", "Request body is required.");
    }

    @Test
    void reportsABodyThatIsNotJson() {
        MvcTestResult result = change("7", "7", "12", "state: COMPLETED");

        assertThatItIsInvalid(result, "<body>", "MALFORMED", "Request body is not valid JSON.");
    }

    @Test
    void reportsAMissingState() {
        MvcTestResult result = change("7", "7", "12", "{}");

        assertThatItIsInvalid(result, "state", "REQUIRED", "State is required.");
    }

    @Test
    void reportsAStateThatDoesNotExist() {
        MvcTestResult result = change("7", "7", "12", """
                { "state": "DONE" }
                """);

        assertThatItIsInvalid(result, "state", "INVALID", "Has an invalid value.");
    }

    @Test
    void reportsAStateSentAsANumber() {
        MvcTestResult result = change("7", "7", "12", """
                { "state": 2 }
                """);

        assertThatItIsInvalid(result, "state", "INVALID", "Has an invalid value.");
    }

    @Test
    void refusesAUserWhoIsNotAllowed() {
        when(changeTaskState.change(any())).thenThrow(new OperationNotAllowedException(7L, 8L));

        MvcTestResult result = change("7", "8", "12", COMPLETE);

        assertThatItIsRefused(result, 403, "OPERATION_NOT_ALLOWED",
                "User 7 is not allowed to perform this operation for user 8.");
    }

    @Test
    void refusesAUserThatDoesNotExist() {
        when(changeTaskState.change(any())).thenThrow(new UserNotFoundException(99L));

        MvcTestResult result = change("99", "99", "12", COMPLETE);

        assertThatItIsRefused(result, 404, "USER_NOT_FOUND", "User 99 does not exist.");
    }

    @Test
    void answersATaskThatDoesNotExistWithNotFound() {
        when(changeTaskState.change(any())).thenThrow(new TaskNotFoundException(taskId));

        MvcTestResult result = change("7", "7", "12", COMPLETE);

        assertThatItIsRefused(result, 404, "TASK_NOT_FOUND", "Task 12 does not exist.");
    }

    @Test
    void answersATaskOfAnotherUserWithNotFound() {
        when(changeTaskState.change(any())).thenThrow(new TaskNotOwnedException(taskId, 7L));

        MvcTestResult result = change("7", "7", "12", COMPLETE);

        assertThatItIsRefused(result, 404, "TASK_NOT_FOUND", "Task 12 does not exist.");
    }

    @Test
    void answersAChangeThatIsNotAllowedWithAConflict() {
        when(changeTaskState.change(any())).thenThrow(
                new IllegalStateTransitionException(taskId, TaskState.COMPLETED, TaskState.PENDING));

        MvcTestResult result = change("7", "7", "12", """
                { "state": "PENDING" }
                """);

        assertThatItIsRefused(result, 409, "ILLEGAL_STATE_TRANSITION",
                "Task 12 cannot change from COMPLETED to PENDING.");
    }

    private MvcTestResult change(String requestingUserId, String userId, String id, String body) {
        return mvc.patch().uri("/v1/users/" + userId + "/tasks/" + id)
                .header("Requesting-User-Id", requestingUserId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body)
                .exchange();
    }

    private void assertThatItIsInvalid(MvcTestResult result, String field, String code, String message) {
        assertThat(result)
                .hasStatus(400)
                .hasContentType(MediaType.APPLICATION_PROBLEM_JSON)
                .bodyJson().isLenientlyEqualTo("""
                        {
                          "code": "VALIDATION_FAILED",
                          "errors": [ { "field": "%s", "code": "%s", "message": "%s" } ]
                        }
                        """.formatted(field, code, message));
        verifyNoInteractions(changeTaskState);
    }

    private static void assertThatItIsRefused(MvcTestResult result, int status, String code, String detail) {
        assertThat(result)
                .hasStatus(status)
                .hasContentType(MediaType.APPLICATION_PROBLEM_JSON)
                .bodyJson().isLenientlyEqualTo("""
                        { "code": "%s", "detail": "%s" }
                        """.formatted(code, detail));
    }
}
