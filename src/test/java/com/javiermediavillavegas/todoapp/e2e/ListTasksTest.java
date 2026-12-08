package com.javiermediavillavegas.todoapp.e2e;

import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * End-to-end test of listing a user's tasks (specs/TODO_APP-49_list-tasks): HTTP request, controller, services,
 * repository and MySQL together. The users and the tasks are created through the API too.
 */
@EndToEndTest
class ListTasksTest {

    /** An id no test gets close to: MySQL assigns them counting from 1. */
    private static final Long UNUSED_USER_ID = 1_000_000_000L;

    @LocalServerPort
    private int port;

    @Value("${server.servlet.context-path}")
    private String contextPath;

    private RestClient client;

    @BeforeEach
    void createClient() {
        client = RestClient.create("http://localhost:" + port + contextPath);
    }

    @Test
    void listsTheTasksOfAUserOldestFirst() {
        Long ada = registerUser("Ada");
        Long grace = registerUser("Grace");
        Task first = createTask(ada, "Buy milk", "Get milk on the way home");
        createTask(grace, "Call mum", "On Sunday");
        Task second = createTask(ada, "Pay rent", "Before the 5th");

        ResponseEntity<Task[]> response = listTasks(ada, ada).toEntity(Task[].class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).containsExactly(first, second);
    }

    @Test
    void refusesAUserWhoAsksForTheTasksOfAnotherUser() {
        Long ada = registerUser("Ada");
        Long grace = registerUser("Grace");

        ResponseEntity<String> response = listTasksKeepingErrors(ada, grace);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(response.getBody())
                .contains("\"code\":\"OPERATION_NOT_ALLOWED\"")
                .contains("User " + ada + " is not allowed to perform this operation for user " + grace + ".");
    }

    @Test
    void answersAUserThatDoesNotExistWithNotFound() {
        ResponseEntity<String> response = listTasksKeepingErrors(UNUSED_USER_ID, UNUSED_USER_ID);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).contains("\"code\":\"USER_NOT_FOUND\"");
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

    private RestClient.ResponseSpec listTasks(Long requestingUserId, Long userId) {
        return client.get().uri("/v1/users/{userId}/tasks", userId)
                .header("Requesting-User-Id", String.valueOf(requestingUserId))
                .retrieve();
    }

    private ResponseEntity<String> listTasksKeepingErrors(Long requestingUserId, Long userId) {
        // Keep the error response to assert on it, instead of an exception.
        return listTasks(requestingUserId, userId)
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
