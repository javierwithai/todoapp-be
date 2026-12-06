package com.javiermediavillavegas.todoapp.e2e;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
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
 * End-to-end test of creating a task (specs/TODO_APP-47_create-task): HTTP request, controller, services, repository
 * and MySQL together. The users are registered through the API too.
 */
@EndToEndTest
class CreateTaskTest {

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
    void createsATaskForARegisteredUserAndSavesIt() {
        Long userId = registerUser("Ada");
        Instant before = Instant.now().truncatedTo(ChronoUnit.MICROS);

        ResponseEntity<Created> response = createTask(userId, userId, """
                { "title": "  Buy milk ", "description": "Get milk on the way home" }
                """).toEntity(Created.class);

        Instant after = Instant.now();
        Created task = response.getBody();
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(task).isNotNull();
        assertThat(task.id()).isNotNull();
        assertThat(task.userId()).isEqualTo(userId);
        assertThat(task.title()).isEqualTo("Buy milk");
        assertThat(task.description()).isEqualTo("Get milk on the way home");
        assertThat(task.state()).isEqualTo("PENDING");
        assertThat(task.creationDate()).isBetween(before, after);
        assertThat(task.completionDate()).isNull();
        assertThat(response.getHeaders().getLocation())
                .hasToString(contextPath + "/v1/users/" + userId + "/tasks/" + task.id());
        assertThat(savedTasks()).containsExactly(task);
    }

    @Test
    void refusesATaskForAnotherUserAndSavesNothing() {
        Long ada = registerUser("Ada");
        Long grace = registerUser("Grace");

        ResponseEntity<String> response = createTask(ada, grace, """
                { "title": "Buy milk", "description": "Get milk" }
                """)
                // Keep the error response to assert on it, instead of an exception.
                .onStatus(HttpStatusCode::isError, (request, error) -> { })
                .toEntity(String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(response.getBody()).contains("\"code\":\"OPERATION_NOT_ALLOWED\"");
        assertThat(savedTasks()).isEmpty();
    }

    private Long registerUser(String name) {
        Registered user = client.post().uri("/v1/users").contentType(MediaType.APPLICATION_JSON)
                .body("{ \"name\": \"" + name + "\", \"surname\": \"Lovelace\" }")
                .retrieve().body(Registered.class);
        assertThat(user).isNotNull();
        return user.id();
    }

    private RestClient.ResponseSpec createTask(Long requestingUserId, Long userId, String body) {
        return client.post().uri("/v1/users/{userId}/tasks", userId)
                .header("Requesting-User-Id", String.valueOf(requestingUserId))
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve();
    }

    /** The tasks as MySQL holds them, oldest id first. The date columns are in UTC. */
    private List<Created> savedTasks() {
        return jdbc.query(
                """
                SELECT id, user_id, title, description, state,
                       DATE_FORMAT(creation_date, '%Y-%m-%dT%H:%i:%s.%fZ') AS created,
                       DATE_FORMAT(completion_date, '%Y-%m-%dT%H:%i:%s.%fZ') AS completed
                FROM tasks ORDER BY id
                """,
                (row, number) -> new Created(row.getLong("id"), row.getLong("user_id"), row.getString("title"),
                        row.getString("description"), row.getString("state"), Instant.parse(row.getString("created")),
                        row.getString("completed") == null ? null : Instant.parse(row.getString("completed"))));
    }

    /** A task as the API describes it, declared here so a change of the response's fields fails the test. */
    private record Created(
            Long id, Long userId, String title, String description, String state, Instant creationDate,
            Instant completionDate) {
    }

    /** The only field of a registered user these tests need. */
    private record Registered(Long id) {
    }
}
