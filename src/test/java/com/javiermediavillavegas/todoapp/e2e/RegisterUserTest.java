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
 * End-to-end test of registering a user (specs/TODO_APP-46_register-user): HTTP request, controller, service,
 * repository and MySQL together.
 */
@EndToEndTest
class RegisterUserTest {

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
    void registersAUserAndSavesIt() {
        Instant before = Instant.now().truncatedTo(ChronoUnit.MICROS);

        ResponseEntity<Registered> response = register("""
                { "name": "  Ada ", "surname": "Lovelace" }
                """).toEntity(Registered.class);

        Instant after = Instant.now();
        Registered user = response.getBody();
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(user).isNotNull();
        assertThat(user.id()).isNotNull();
        assertThat(user.name()).isEqualTo("Ada");
        assertThat(user.surname()).isEqualTo("Lovelace");
        assertThat(user.creationDate()).isBetween(before, after);
        assertThat(response.getHeaders().getLocation()).hasToString(contextPath + "/v1/users/" + user.id());
        assertThat(savedUsers()).containsExactly(user);
    }

    @Test
    void refusesABlankNameAndSavesNothing() {
        ResponseEntity<String> response = register("""
                { "name": "   ", "surname": "Lovelace" }
                """)
                // Keep the error response to assert on it, instead of an exception.
                .onStatus(HttpStatusCode::isError, (request, error) -> { })
                .toEntity(String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody())
                .contains("\"code\":\"VALIDATION_FAILED\"")
                .contains("\"field\":\"name\"")
                .contains("\"code\":\"REQUIRED\"");
        assertThat(savedUsers()).isEmpty();
    }

    @Test
    void registersTheSameNameAndSurnameTwiceAsTwoUsers() {
        String ada = """
                { "name": "Ada", "surname": "Lovelace" }
                """;

        Registered first = register(ada).body(Registered.class);
        Registered second = register(ada).body(Registered.class);

        assertThat(first).isNotNull();
        assertThat(second).isNotNull();
        assertThat(second.id()).isNotEqualTo(first.id());
        assertThat(savedUsers()).containsExactly(first, second);
    }

    private RestClient.ResponseSpec register(String body) {
        return client.post().uri("/v1/users").contentType(MediaType.APPLICATION_JSON).body(body).retrieve();
    }

    /** The users as MySQL holds them, oldest id first. The creation_date column is in UTC. */
    private List<Registered> savedUsers() {
        return jdbc.query(
                """
                SELECT id, name, surname, DATE_FORMAT(creation_date, '%Y-%m-%dT%H:%i:%s.%fZ') AS created
                FROM users ORDER BY id
                """,
                (row, number) -> new Registered(row.getLong("id"), row.getString("name"), row.getString("surname"),
                        Instant.parse(row.getString("created"))));
    }

    /** A user as the API describes it, declared here so a change of the response's fields fails the test. */
    private record Registered(Long id, String name, String surname, Instant creationDate) {
    }
}
