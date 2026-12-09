package com.javiermediavillavegas.todoapp.controller;

import com.javiermediavillavegas.todoapp.controller.adapter.TaskAdapter;
import com.javiermediavillavegas.todoapp.controller.validator.ChangeTaskStateRequestValidator;
import com.javiermediavillavegas.todoapp.controller.validator.CreateTaskRequestValidator;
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
import java.io.UnsupportedEncodingException;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Slice test of {@code GET /v1/users/{userId}/tasks/{taskId}}, with the {@link RetrieveTask} IN port mocked. Its tests
 * run one after another because they share that mock: in parallel, one test's stubbing would answer another's request.
 */
@WebMvcTest(TaskController.class)
@Import({CreateTaskRequestValidator.class, ChangeTaskStateRequestValidator.class, TaskAdapter.class})
@Execution(ExecutionMode.SAME_THREAD)
class TaskControllerRetrieveTest {

    private static final Instant CREATED = Instant.parse("2026-12-01T09:30:00.123456Z");
    private static final Instant COMPLETED = Instant.parse("2026-12-02T18:45:10.654321Z");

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
    void returnsAPendingTaskWithNoCompletionDateAndNoLocation() {
        when(retrieveTask.retrieve(any())).thenReturn(
                new Task(12L, 7L, "Buy milk", "Get milk", TaskState.PENDING, CREATED, null));

        MvcTestResult result = retrieve("7", "7", "12");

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
                          "state": "PENDING",
                          "creationDate": "2026-12-01T09:30:00.123456Z",
                          "completionDate": null
                        }
                        """);
    }

    @Test
    void returnsAnInProgressTask() {
        when(retrieveTask.retrieve(any())).thenReturn(
                new Task(12L, 7L, "Buy milk", "Get milk", TaskState.IN_PROGRESS, CREATED, null));

        assertThat(retrieve("7", "7", "12"))
                .hasStatus(200)
                .bodyJson().isLenientlyEqualTo("""
                        { "state": "IN_PROGRESS", "completionDate": null }
                        """);
    }

    @Test
    void returnsACompletedTaskWithItsCompletionDate() {
        when(retrieveTask.retrieve(any())).thenReturn(
                new Task(12L, 7L, "Buy milk", "Get milk", TaskState.COMPLETED, CREATED, COMPLETED));

        assertThat(retrieve("7", "7", "12"))
                .hasStatus(200)
                .bodyJson().isLenientlyEqualTo("""
                        { "state": "COMPLETED", "completionDate": "2026-12-02T18:45:10.654321Z" }
                        """);
    }

    @Test
    void passesTheUsersAndTheTaskIdOn() {
        when(retrieveTask.retrieve(any())).thenReturn(
                new Task(12L, 7L, "Buy milk", "Get milk", TaskState.PENDING, CREATED, null));

        assertThat(retrieve("8", "7", "12")).hasStatus(200);

        verify(retrieveTask).retrieve(new RetrieveTask.Input(8L, 7L, 12L));
    }

    @Test
    void reportsAMissingRequestingUserHeader() {
        MvcTestResult result = mvc.get().uri("/v1/users/7/tasks/12").exchange();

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
        verifyNoInteractions(retrieveTask);
    }

    @Test
    void reportsARequestingUserThatIsNotANumber() {
        assertThat(retrieve("abc", "7", "12"))
                .hasStatus(400)
                .bodyJson().isLenientlyEqualTo("""
                        {
                          "code": "VALIDATION_FAILED",
                          "errors": [
                            { "field": "Requesting-User-Id", "code": "INVALID", "message": "Must be a number." }
                          ]
                        }
                        """);
        verifyNoInteractions(retrieveTask);
    }

    @Test
    void reportsAUserIdInThePathThatIsNotANumber() {
        assertThat(retrieve("7", "abc", "12"))
                .hasStatus(400)
                .bodyJson().isLenientlyEqualTo("""
                        {
                          "code": "VALIDATION_FAILED",
                          "errors": [
                            { "field": "userId", "code": "INVALID", "message": "Must be a number." }
                          ]
                        }
                        """);
        verifyNoInteractions(retrieveTask);
    }

    @Test
    void reportsATaskIdInThePathThatIsNotANumber() {
        assertThat(retrieve("7", "7", "abc"))
                .hasStatus(400)
                .bodyJson().isLenientlyEqualTo("""
                        {
                          "code": "VALIDATION_FAILED",
                          "errors": [
                            { "field": "taskId", "code": "INVALID", "message": "Must be a number." }
                          ]
                        }
                        """);
        verifyNoInteractions(retrieveTask);
    }

    @Test
    void refusesAUserWhoIsNotAllowed() {
        when(retrieveTask.retrieve(any())).thenThrow(new OperationNotAllowedException(7L, 8L));

        assertThat(retrieve("7", "8", "12"))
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
        when(retrieveTask.retrieve(any())).thenThrow(new UserNotFoundException(99L));

        assertThat(retrieve("99", "99", "12"))
                .hasStatus(404)
                .hasContentType(MediaType.APPLICATION_PROBLEM_JSON)
                .bodyJson().isLenientlyEqualTo("""
                        {
                          "code": "USER_NOT_FOUND",
                          "detail": "User 99 does not exist."
                        }
                        """);
    }

    @Test
    void answersATaskThatDoesNotExistWithNotFound() {
        when(retrieveTask.retrieve(any())).thenThrow(new TaskNotFoundException(404L));

        assertThat(retrieve("7", "7", "404"))
                .hasStatus(404)
                .hasContentType(MediaType.APPLICATION_PROBLEM_JSON)
                .bodyJson().isLenientlyEqualTo("""
                        {
                          "code": "TASK_NOT_FOUND",
                          "detail": "Task 404 does not exist."
                        }
                        """);
    }

    @Test
    void answersATaskOfAnotherUserWithTheSameBodyAsATaskThatDoesNotExist() throws UnsupportedEncodingException {
        when(retrieveTask.retrieve(any()))
                .thenThrow(new TaskNotOwnedException(12L, 7L))
                .thenThrow(new TaskNotFoundException(12L));

        MvcTestResult ofAnotherUser = retrieve("7", "7", "12");
        MvcTestResult missing = retrieve("7", "7", "12");

        assertThat(ofAnotherUser).hasStatus(404);
        assertThat(ofAnotherUser.getResponse().getContentAsString())
                .isEqualTo(missing.getResponse().getContentAsString());
    }

    private MvcTestResult retrieve(String requestingUserId, String userId, String taskId) {
        return mvc.get().uri("/v1/users/" + userId + "/tasks/" + taskId)
                .header("Requesting-User-Id", requestingUserId)
                .exchange();
    }
}
