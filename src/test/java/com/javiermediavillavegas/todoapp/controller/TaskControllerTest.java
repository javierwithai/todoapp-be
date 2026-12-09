package com.javiermediavillavegas.todoapp.controller;

import com.javiermediavillavegas.todoapp.controller.adapter.TaskAdapter;
import com.javiermediavillavegas.todoapp.controller.validator.ChangeTaskStateRequestValidator;
import com.javiermediavillavegas.todoapp.controller.validator.CreateTaskRequestValidator;
import com.javiermediavillavegas.todoapp.domain.exception.InvalidTaskDetailsException;
import com.javiermediavillavegas.todoapp.domain.exception.InvalidTaskDetailsException.Violation;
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

import static com.javiermediavillavegas.todoapp.domain.exception.InvalidTaskDetailsException.Property.DESCRIPTION;
import static com.javiermediavillavegas.todoapp.domain.exception.InvalidTaskDetailsException.Property.TITLE;
import static com.javiermediavillavegas.todoapp.domain.exception.InvalidTaskDetailsException.Reason.BLANK;
import static com.javiermediavillavegas.todoapp.domain.exception.InvalidTaskDetailsException.Reason.TOO_LONG;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Slice test of {@code POST /v1/users/{userId}/tasks}, with the {@link CreateTask} IN port mocked. Its tests run one
 * after another because they share that mock: in parallel, one test's stubbing would answer another's request.
 */
@WebMvcTest(TaskController.class)
@Import({CreateTaskRequestValidator.class, ChangeTaskStateRequestValidator.class, TaskAdapter.class})
@Execution(ExecutionMode.SAME_THREAD)
class TaskControllerTest {

    private static final Task MILK = new Task(
            12L, 7L, "Buy milk", "Get milk", TaskState.PENDING, Instant.parse("2026-12-01T09:30:00.123456Z"), null);

    private static final String VALID_BODY = """
            { "title": "Buy milk", "description": "Get milk" }
            """;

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
    void createsATaskAndReturnsIt() {
        when(createTask.create(any())).thenReturn(MILK);

        assertThat(create("7", "7", VALID_BODY))
                .hasStatus(201)
                .hasContentType(MediaType.APPLICATION_JSON)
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
    void pointsToTheNewTaskInTheLocationHeaderIncludingTheContextPath() {
        when(createTask.create(any())).thenReturn(MILK);

        MvcTestResult result = mvc.post().uri("/todo-app/v1/users/7/tasks").contextPath("/todo-app")
                .header("Requesting-User-Id", "7")
                .contentType(MediaType.APPLICATION_JSON)
                .content(VALID_BODY)
                .exchange();

        assertThat(result).hasStatus(201).hasHeader("Location", "/todo-app/v1/users/7/tasks/12");
    }

    @Test
    void passesTheUsersAndTheValuesOnAsTheClientSentThem() {
        when(createTask.create(any())).thenReturn(MILK);

        assertThat(create("8", "7", """
                { "title": "  Buy milk ", "description": "Get milk" }
                """)).hasStatus(201);

        verify(createTask).create(new CreateTask.Input(8L, 7L, "  Buy milk ", "Get milk"));
    }

    @Test
    void reportsAMissingRequestingUserHeader() {
        MvcTestResult result = mvc.post().uri("/v1/users/7/tasks")
                .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY).exchange();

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
        verifyNoInteractions(createTask);
    }

    @Test
    void reportsARequestingUserThatIsNotANumber() {
        assertThat(create("abc", "7", VALID_BODY))
                .hasStatus(400)
                .bodyJson().isLenientlyEqualTo("""
                        {
                          "code": "VALIDATION_FAILED",
                          "errors": [
                            { "field": "Requesting-User-Id", "code": "INVALID", "message": "Must be a number." }
                          ]
                        }
                        """);
        verifyNoInteractions(createTask);
    }

    @Test
    void reportsAUserIdInThePathThatIsNotANumber() {
        assertThat(create("7", "abc", VALID_BODY))
                .hasStatus(400)
                .bodyJson().isLenientlyEqualTo("""
                        {
                          "code": "VALIDATION_FAILED",
                          "errors": [
                            { "field": "userId", "code": "INVALID", "message": "Must be a number." }
                          ]
                        }
                        """);
        verifyNoInteractions(createTask);
    }

    @Test
    void reportsEveryMissingFieldWithoutCreatingAnything() {
        assertThat(create("7", "7", "{}"))
                .hasStatus(400)
                .hasContentType(MediaType.APPLICATION_PROBLEM_JSON)
                .bodyJson().isLenientlyEqualTo("""
                        {
                          "code": "VALIDATION_FAILED",
                          "errors": [
                            { "field": "title", "code": "REQUIRED", "message": "Title is required." },
                            { "field": "description", "code": "REQUIRED", "message": "Description is required." }
                          ]
                        }
                        """);
        verifyNoInteractions(createTask);
    }

    @Test
    void reportsABodyThatIsNotJson() {
        assertThat(create("7", "7", "title: Buy milk"))
                .hasStatus(400)
                .bodyJson().isLenientlyEqualTo("""
                        {
                          "code": "VALIDATION_FAILED",
                          "errors": [
                            { "field": "<body>", "code": "MALFORMED", "message": "Request body is not valid JSON." }
                          ]
                        }
                        """);
        verifyNoInteractions(createTask);
    }

    @Test
    void reportsAFieldOfTheWrongType() {
        assertThat(create("7", "7", """
                { "title": ["Buy milk"], "description": "Get milk" }
                """))
                .hasStatus(400)
                .bodyJson().isLenientlyEqualTo("""
                        {
                          "code": "VALIDATION_FAILED",
                          "errors": [
                            { "field": "title", "code": "INVALID", "message": "Has an invalid value." }
                          ]
                        }
                        """);
        verifyNoInteractions(createTask);
    }

    @Test
    void reportsTheValuesTheDomainRejects() {
        when(createTask.create(any())).thenThrow(new InvalidTaskDetailsException(
                List.of(new Violation(TITLE, BLANK), new Violation(DESCRIPTION, TOO_LONG)), 100, 1000));

        assertThat(create("7", "7", """
                { "title": " ", "description": "too long" }
                """))
                .hasStatus(400)
                .hasContentType(MediaType.APPLICATION_PROBLEM_JSON)
                .bodyJson().isLenientlyEqualTo("""
                        {
                          "code": "VALIDATION_FAILED",
                          "errors": [
                            { "field": "title", "code": "REQUIRED", "message": "Must not be blank." },
                            { "field": "description", "code": "TOO_LONG",
                              "message": "Must be at most 1000 characters." }
                          ]
                        }
                        """);
    }

    @Test
    void refusesAUserWhoIsNotAllowed() {
        when(createTask.create(any())).thenThrow(new OperationNotAllowedException(7L, 8L));

        assertThat(create("7", "8", VALID_BODY))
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
        when(createTask.create(any())).thenThrow(new UserNotFoundException(99L));

        assertThat(create("99", "99", VALID_BODY))
                .hasStatus(404)
                .hasContentType(MediaType.APPLICATION_PROBLEM_JSON)
                .bodyJson().isLenientlyEqualTo("""
                        {
                          "code": "USER_NOT_FOUND",
                          "detail": "User 99 does not exist."
                        }
                        """);
    }

    private MvcTestResult create(String requestingUserId, String userId, String body) {
        return mvc.post().uri("/v1/users/" + userId + "/tasks")
                .header("Requesting-User-Id", requestingUserId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body)
                .exchange();
    }
}
