package com.javiermediavillavegas.todoapp.e2e;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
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
 * End-to-end test of changing the state of a task (specs/TODO_APP-50_complete-task): HTTP request, controller,
 * services, repository and MySQL together. The users and the tasks are created through the API too.
 */
@EndToEndTest
class ChangeTaskStateTest {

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
    void startsCompletesAndReopensATaskSavingEveryChange() {
        Long ada = registerUser("Ada");
        Long taskId = createTask(ada).id();

        Task started = changeState(ada, ada, taskId, "IN_PROGRESS").toEntity(Task.class).getBody();

        assertThat(started).isNotNull();
        assertThat(started.state()).isEqualTo("IN_PROGRESS");
        assertThat(started.completionDate()).isNull();
        assertThat(storedTask(taskId)).isEqualTo(started);

        Instant before = Instant.now().truncatedTo(ChronoUnit.MICROS);
        Task completed = changeState(ada, ada, taskId, "COMPLETED").toEntity(Task.class).getBody();

        assertThat(completed).isNotNull();
        assertThat(completed.state()).isEqualTo("COMPLETED");
        assertThat(completed.completionDate()).isBetween(before, Instant.now());
        assertThat(storedTask(taskId)).isEqualTo(completed);

        Task reopened = changeState(ada, ada, taskId, "IN_PROGRESS").toEntity(Task.class).getBody();

        assertThat(reopened).isEqualTo(started);
        assertThat(storedTask(taskId)).isEqualTo(started);
    }

    @Test
    void completesAPendingTaskAndSavesIt() {
        Long ada = registerUser("Ada");
        Long taskId = createTask(ada).id();
        Instant before = Instant.now().truncatedTo(ChronoUnit.MICROS);

        Task completed = changeState(ada, ada, taskId, "COMPLETED").toEntity(Task.class).getBody();

        assertThat(completed).isNotNull();
        assertThat(completed.state()).isEqualTo("COMPLETED");
        assertThat(completed.completionDate()).isBetween(before, Instant.now());
        assertThat(storedTask(taskId)).isEqualTo(completed);
    }

    @Test
    void refusesToSetACompletedTaskBackToPendingAndLeavesItAsItWas() {
        Long ada = registerUser("Ada");
        Long taskId = createTask(ada).id();
        changeState(ada, ada, taskId, "COMPLETED").toBodilessEntity();
        Task completed = storedTask(taskId);

        ResponseEntity<String> response = changeStateKeepingErrors(ada, ada, taskId, "PENDING");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody()).contains("\"code\":\"ILLEGAL_STATE_TRANSITION\"");
        assertThat(storedTask(taskId)).isEqualTo(completed);
    }

    @Test
    void refusesToSetATaskInProgressBackToPendingAndLeavesItAsItWas() {
        Long ada = registerUser("Ada");
        Long taskId = createTask(ada).id();
        changeState(ada, ada, taskId, "IN_PROGRESS").toBodilessEntity();
        Task inProgress = storedTask(taskId);

        ResponseEntity<String> response = changeStateKeepingErrors(ada, ada, taskId, "PENDING");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody()).contains("\"code\":\"ILLEGAL_STATE_TRANSITION\"");
        assertThat(storedTask(taskId)).isEqualTo(inProgress);
    }

    @Test
    void refusesAUserWhoChangesTheTaskOfAnotherUser() {
        Long ada = registerUser("Ada");
        Long grace = registerUser("Grace");
        Task gracesTask = createTask(grace);

        ResponseEntity<String> response = changeStateKeepingErrors(ada, grace, gracesTask.id(), "COMPLETED");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(response.getBody()).contains("\"code\":\"OPERATION_NOT_ALLOWED\"");
        assertThat(storedTask(gracesTask.id())).isEqualTo(gracesTask);
    }

    private Long registerUser(String name) {
        Registered user = client.post().uri("/v1/users").contentType(MediaType.APPLICATION_JSON)
                .body("{ \"name\": \"" + name + "\", \"surname\": \"Lovelace\" }")
                .retrieve().body(Registered.class);
        assertThat(user).isNotNull();
        return user.id();
    }

    private Task createTask(Long userId) {
        Task task = client.post().uri("/v1/users/{userId}/tasks", userId)
                .header("Requesting-User-Id", String.valueOf(userId))
                .contentType(MediaType.APPLICATION_JSON)
                .body("{ \"title\": \"Buy milk\", \"description\": \"Get milk\" }")
                .retrieve().body(Task.class);
        assertThat(task).isNotNull();
        return task;
    }

    private RestClient.ResponseSpec changeState(Long requestingUserId, Long userId, Long taskId, String state) {
        return client.patch().uri("/v1/users/{userId}/tasks/{taskId}", userId, taskId)
                .header("Requesting-User-Id", String.valueOf(requestingUserId))
                .contentType(MediaType.APPLICATION_JSON)
                .body("{ \"state\": \"" + state + "\" }")
                .retrieve();
    }

    private ResponseEntity<String> changeStateKeepingErrors(
            Long requestingUserId, Long userId, Long taskId, String state) {
        // Keep the error response to assert on it, instead of an exception.
        return changeState(requestingUserId, userId, taskId, state)
                .onStatus(HttpStatusCode::isError, (request, error) -> { })
                .toEntity(String.class);
    }

    /** A task as MySQL holds it. The date columns are in UTC. */
    private Task storedTask(Long taskId) {
        return jdbc.queryForObject(
                """
                SELECT id, user_id, title, description, state,
                       DATE_FORMAT(creation_date, '%Y-%m-%dT%H:%i:%s.%fZ') AS created,
                       DATE_FORMAT(completion_date, '%Y-%m-%dT%H:%i:%s.%fZ') AS completed
                FROM tasks WHERE id = ?
                """,
                (row, number) -> new Task(row.getLong("id"), row.getLong("user_id"), row.getString("title"),
                        row.getString("description"), row.getString("state"), Instant.parse(row.getString("created")),
                        row.getString("completed") == null ? null : Instant.parse(row.getString("completed"))),
                taskId);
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
