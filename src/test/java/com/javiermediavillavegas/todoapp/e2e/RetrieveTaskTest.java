package com.javiermediavillavegas.todoapp.e2e;

import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * End-to-end test of retrieving a task (specs/TODO_APP-48_retrieve-task): HTTP request, controller, services,
 * repository and MySQL together. The users and the tasks are created through the API too.
 */
@EndToEndTest
class RetrieveTaskTest {

    /** An id no test gets close to: MySQL assigns them counting from 1. */
    private static final Long UNUSED_TASK_ID = 1_000_000_000L;

    @LocalServerPort
    private int port;

    @Value("${server.servlet.context-path}")
    private String contextPath;

    @Autowired
    private JdbcTemplate jdbc;

    private RestClient client;

    @BeforeEach
    void createClient() {
        client = RestClient.create("http://localhost:" + port + contextPath);
    }

    @Test
    void retrievesATaskItsUserCreated() {
        Long userId = registerUser("Ada");
        Task created = createTask(userId, "Buy milk", "Get milk on the way home");

        ResponseEntity<Task> response = retrieveTask(userId, userId, created.id()).toEntity(Task.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(created);
        assertThat(response.getHeaders().getLocation()).isNull();
    }

    @Test
    void answersATaskOfAnotherUserExactlyLikeATaskThatDoesNotExist() {
        Long ada = registerUser("Ada");
        Long grace = registerUser("Grace");
        Task adasTask = createTask(ada, "Buy milk", "Get milk");

        ResponseEntity<String> ofAnotherUser = retrieveTaskKeepingErrors(grace, grace, adasTask.id());
        // TODO(2026-12-06, Javier): delete the task through the API once tasks can be removed, instead of through JDBC.
        // The API cannot delete a task. The task is removed straight from MySQL so that the same id is asked for twice:
        // the 404 detail names the id, so two different ids would differ even if nothing leaked.
        jdbc.update("DELETE FROM tasks WHERE id = ?", adasTask.id());
        ResponseEntity<String> missing = retrieveTaskKeepingErrors(grace, grace, adasTask.id());

        assertThat(ofAnotherUser.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(ofAnotherUser.getBody()).contains("\"code\":\"TASK_NOT_FOUND\"");
        assertThat(ofAnotherUser.getStatusCode()).isEqualTo(missing.getStatusCode());
        assertThat(ofAnotherUser.getBody()).isEqualTo(missing.getBody());
    }

    @Test
    void answersATaskThatDoesNotExistWithNotFound() {
        Long userId = registerUser("Ada");

        ResponseEntity<String> response = retrieveTaskKeepingErrors(userId, userId, UNUSED_TASK_ID);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody())
                .contains("\"code\":\"TASK_NOT_FOUND\"")
                .contains("Task " + UNUSED_TASK_ID + " does not exist.");
    }

    @Test
    void refusesAUserWhoAsksForTheTasksOfAnotherUserWhetherOrNotTheTaskExists() {
        Long ada = registerUser("Ada");
        Long grace = registerUser("Grace");
        Task gracesTask = createTask(grace, "Buy milk", "Get milk");

        ResponseEntity<String> existing = retrieveTaskKeepingErrors(ada, grace, gracesTask.id());
        ResponseEntity<String> missing = retrieveTaskKeepingErrors(ada, grace, UNUSED_TASK_ID);

        assertThat(existing.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(existing.getBody()).contains("\"code\":\"OPERATION_NOT_ALLOWED\"");
        assertThat(missing.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(missing.getBody()).isEqualTo(existing.getBody());
    }

    private Long registerUser(String name) {
        Registered user = client.post().uri("/v1/users").contentType(MediaType.APPLICATION_JSON)
                .body("{ \"name\": \"" + name + "\", \"surname\": \"Lovelace\" }")
                .retrieve().body(Registered.class);
        assertThat(user).isNotNull();
        return user.id();
    }

    private Task createTask(Long userId, String title, String description) {
        Task task = client.post().uri("/v1/users/{userId}/tasks", userId)
                .header("Requesting-User-Id", String.valueOf(userId))
                .contentType(MediaType.APPLICATION_JSON)
                .body("{ \"title\": \"" + title + "\", \"description\": \"" + description + "\" }")
                .retrieve().body(Task.class);
        assertThat(task).isNotNull();
        return task;
    }

    private RestClient.ResponseSpec retrieveTask(Long requestingUserId, Long userId, Long taskId) {
        return client.get().uri("/v1/users/{userId}/tasks/{taskId}", userId, taskId)
                .header("Requesting-User-Id", String.valueOf(requestingUserId))
                .retrieve();
    }

    private ResponseEntity<String> retrieveTaskKeepingErrors(Long requestingUserId, Long userId, Long taskId) {
        // Keep the error response to assert on it, instead of an exception.
        return retrieveTask(requestingUserId, userId, taskId)
                .onStatus(HttpStatusCode::isError, (request, error) -> { })
                .toEntity(String.class);
    }

    /** A task as the API describes it, declared here so a change of the response's fields fails the test. */
    private record Task(
            Long id, Long userId, String title, String description, String state, Instant creationDate,
            Instant completionDate) {
    }

    /** The only field of a registered user these tests need. */
    private record Registered(Long id) {
    }
}
