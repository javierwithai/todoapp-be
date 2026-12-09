package com.javiermediavillavegas.todoapp.controller;

import com.javiermediavillavegas.todoapp.controller.adapter.TaskAdapter;
import com.javiermediavillavegas.todoapp.controller.validator.ChangeTaskStateRequestValidator;
import com.javiermediavillavegas.todoapp.controller.validator.CreateTaskRequestValidator;
import com.javiermediavillavegas.todoapp.domain.exception.OperationNotAllowedException;
import com.javiermediavillavegas.todoapp.domain.exception.UserNotFoundException;
import com.javiermediavillavegas.todoapp.domain.model.Task;
import com.javiermediavillavegas.todoapp.domain.model.TaskState;
import com.javiermediavillavegas.todoapp.domain.services.inports.ChangeTaskState;
import com.javiermediavillavegas.todoapp.domain.services.inports.CreateTask;
import com.javiermediavillavegas.todoapp.domain.services.inports.ListTasks;
import com.javiermediavillavegas.todoapp.domain.services.inports.RetrieveTask;
import java.time.Instant;
import java.util.List;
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
 * Slice test of {@code GET /v1/users/{userId}/tasks}, with the {@link ListTasks} IN port mocked. Its tests run one
 * after another because they share that mock: in parallel, one test's stubbing would answer another's request.
 */
@WebMvcTest(TaskController.class)
@Import({CreateTaskRequestValidator.class, ChangeTaskStateRequestValidator.class, TaskAdapter.class})
@Execution(ExecutionMode.SAME_THREAD)
class TaskControllerListTest {

    @Autowired
    private MockMvcTester mvc;

    @MockitoBean
    private CreateTask createTask;

    @MockitoBean
    private ChangeTaskState changeTaskState;

    @MockitoBean
    private RetrieveTask retrieveTask;

    @MockitoBean
    private ListTasks listTasks;

    @Test
    void returnsTheTasksInEveryStateInTheOrderTheyAreListed() {
        when(listTasks.list(new ListTasks.Input(7L, 7L))).thenReturn(List.of(
                new Task(12L, 7L, "Buy milk", "Get milk", TaskState.PENDING,
                        Instant.parse("2026-12-01T09:30:00.123456Z"), null),
                new Task(15L, 7L, "Pay rent", "Before the 5th", TaskState.IN_PROGRESS,
                        Instant.parse("2026-12-02T09:30:00Z"), null),
                new Task(18L, 7L, "Call mum", "On Sunday", TaskState.COMPLETED,
                        Instant.parse("2026-12-03T09:30:00Z"), Instant.parse("2026-12-04T18:45:10.654321Z"))));

        MvcTestResult result = list("7", "7");

        assertThat(result)
                .hasStatus(200)
                .hasContentType(MediaType.APPLICATION_JSON)
                .doesNotContainHeader("Location")
                .bodyJson().isStrictlyEqualTo("""
                        [
                          {
                            "id": 12,
                            "userId": 7,
                            "title": "Buy milk",
                            "description": "Get milk",
                            "state": "PENDING",
                            "creationDate": "2026-12-01T09:30:00.123456Z",
                            "completionDate": null
                          },
                          {
                            "id": 15,
                            "userId": 7,
                            "title": "Pay rent",
                            "description": "Before the 5th",
                            "state": "IN_PROGRESS",
                            "creationDate": "2026-12-02T09:30:00Z",
                            "completionDate": null
                          },
                          {
                            "id": 18,
                            "userId": 7,
                            "title": "Call mum",
                            "description": "On Sunday",
                            "state": "COMPLETED",
                            "creationDate": "2026-12-03T09:30:00Z",
                            "completionDate": "2026-12-04T18:45:10.654321Z"
                          }
                        ]
                        """);
    }

    @Test
    void returnsAnEmptyListForAUserWithNoTasks() {
        when(listTasks.list(any())).thenReturn(List.of());

        assertThat(list("7", "7"))
                .hasStatus(200)
                .hasContentType(MediaType.APPLICATION_JSON)
                .bodyJson().isStrictlyEqualTo("[]");
    }

    @Test
    void reportsAMissingRequestingUserHeader() {
        MvcTestResult result = mvc.get().uri("/v1/users/7/tasks").exchange();

        assertThat(result)
                .hasStatus(400)
                .hasContentType(MediaType.APPLICATION_PROBLEM_JSON)
                .bodyJson().isLenientlyEqualTo("""
                        {
                          "code": "VALIDATION_FAILED",
                          "errors": [
                            { "field": "Requesting-User-Id", "code": "REQUIRED", "message": "Header is required." }
                          ]
                        }
                        """);
        verifyNoInteractions(listTasks);
    }

    @Test
    void reportsARequestingUserThatIsNotANumber() {
        assertThat(list("abc", "7"))
                .hasStatus(400)
                .bodyJson().isLenientlyEqualTo("""
                        {
                          "code": "VALIDATION_FAILED",
                          "errors": [
                            { "field": "Requesting-User-Id", "code": "INVALID", "message": "Must be a number." }
                          ]
                        }
                        """);
        verifyNoInteractions(listTasks);
    }

    @Test
    void reportsAUserIdInThePathThatIsNotANumber() {
        assertThat(list("7", "abc"))
                .hasStatus(400)
                .bodyJson().isLenientlyEqualTo("""
                        {
                          "code": "VALIDATION_FAILED",
                          "errors": [
                            { "field": "userId", "code": "INVALID", "message": "Must be a number." }
                          ]
                        }
                        """);
        verifyNoInteractions(listTasks);
    }

    @Test
    void refusesAUserWhoIsNotAllowed() {
        when(listTasks.list(any())).thenThrow(new OperationNotAllowedException(7L, 8L));

        assertThat(list("7", "8"))
                .hasStatus(403)
                .hasContentType(MediaType.APPLICATION_PROBLEM_JSON)
                .bodyJson().isLenientlyEqualTo("""
                        {
                          "code": "OPERATION_NOT_ALLOWED",
                          "detail": "User 7 is not allowed to perform this operation for user 8."
                        }
                        """);
    }

    @Test
    void refusesAUserThatDoesNotExist() {
        when(listTasks.list(any())).thenThrow(new UserNotFoundException(99L));

        assertThat(list("99", "99"))
                .hasStatus(404)
                .hasContentType(MediaType.APPLICATION_PROBLEM_JSON)
                .bodyJson().isLenientlyEqualTo("""
                        {
                          "code": "USER_NOT_FOUND",
                          "detail": "User 99 does not exist."
                        }
                        """);
    }

    private MvcTestResult list(String requestingUserId, String userId) {
        return mvc.get().uri("/v1/users/" + userId + "/tasks")
                .header("Requesting-User-Id", requestingUserId)
                .exchange();
    }
}
