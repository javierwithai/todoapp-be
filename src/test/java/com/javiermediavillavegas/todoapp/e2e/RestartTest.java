package com.javiermediavillavegas.todoapp.e2e;

import com.javiermediavillavegas.todoapp.DatabaseTest;
import com.javiermediavillavegas.todoapp.TestcontainersConfiguration;
import java.io.File;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.web.client.RestClient;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mysql.MySQLContainer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import static org.awaitility.Awaitility.await;

/**
 * End-to-end test of keeping users and tasks across restarts (specs/TODO_APP-51_durable-storage). Unlike the other
 * end-to-end tests, it runs the packaged jar as a separate process, so that nothing held in memory survives the
 * restart. Its database is its own, new for this test.
 */
@Testcontainers
@ResourceLock(DatabaseTest.DATABASE)
@Execution(ExecutionMode.SAME_THREAD)
class RestartTest {

    private static final String CONTEXT_PATH = "/restart-test";

    /** How a Java process ends after SIGTERM, once its shutdown has run. A forced kill ends with 137. */
    private static final int EXIT_AFTER_SIGTERM = 143;

    /** The timeouts are there for the same reason as in {@link TestcontainersConfiguration}. */
    @Container
    private static final MySQLContainer MYSQL = new MySQLContainer(TestcontainersConfiguration.MYSQL_IMAGE)
            .withUrlParam("connectTimeout", "10000")
            .withUrlParam("socketTimeout", "30000");

    private static Path jar;

    private Process app;

    private RestClient client;

    @BeforeAll
    static void buildTheJarIfNeeded() throws IOException, InterruptedException {
        jar = PackagedJar.upToDate();
    }

    @AfterEach
    void killTheAppIfTheTestLeftItRunning() {
        if (app != null) {
            app.destroyForcibly();
        }
    }

    @Test
    void keepsUsersAndTasksAcrossARestartOfTheApp() throws IOException, InterruptedException {
        startApp();
        Long ada = registerUser("Ada", "Lovelace");
        Long pending = createTask(ada);
        Long inProgress = createTask(ada);
        changeState(ada, inProgress, "IN_PROGRESS");
        Long completed = createTask(ada);
        changeState(ada, completed, "COMPLETED");
        Long reopened = createTask(ada);
        changeState(ada, reopened, "COMPLETED");
        changeState(ada, reopened, "IN_PROGRESS");
        JdbcTemplate jdbc = new JdbcTemplate(
                new DriverManagerDataSource(MYSQL.getJdbcUrl(), MYSQL.getUsername(), MYSQL.getPassword()));
        Map<String, Object> storedUser = storedUser(jdbc, ada);
        List<Map<String, Object>> storedTasks = storedTasks(jdbc, ada);
        String listedTasks = listTasks(ada);

        stopApp();
        startApp();

        assertThat(storedUser(jdbc, ada))
                .isEqualTo(storedUser)
                .containsEntry("name", "Ada")
                .containsEntry("surname", "Lovelace");
        assertThat(storedTasks(jdbc, ada))
                .isEqualTo(storedTasks)
                .extracting(task -> task.get("id"), task -> task.get("title"), task -> task.get("description"),
                        task -> task.get("state"), task -> task.get("completion_date") != null)
                .containsExactly(
                        tuple(pending, "Buy milk 🥛", "2 bottles\nSemi-skimmed", "PENDING", false),
                        tuple(inProgress, "Buy milk 🥛", "2 bottles\nSemi-skimmed", "IN_PROGRESS", false),
                        tuple(completed, "Buy milk 🥛", "2 bottles\nSemi-skimmed", "COMPLETED", true),
                        tuple(reopened, "Buy milk 🥛", "2 bottles\nSemi-skimmed", "IN_PROGRESS", false));
        assertThat(listTasks(ada)).isEqualTo(listedTasks);

        Long grace = registerUser("Grace", "Hopper");
        Long gracesTask = createTask(grace);

        assertThat(grace).isNotEqualTo(ada);
        assertThat(gracesTask).isNotIn(pending, inProgress, completed, reopened);
        assertThat(storedUser(jdbc, ada)).isEqualTo(storedUser);
        assertThat(storedTasks(jdbc, ada)).isEqualTo(storedTasks);
    }

    /**
     * Starts the jar with the production profile, so it can only use the database given here, and waits until it
     * accepts connections. Its output goes to restart-test.log, next to the jar.
     */
    private void startApp() throws IOException {
        File log = jar.resolveSibling("restart-test.log").toFile();
        int port = freePort();
        app = new ProcessBuilder(
                Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                "-jar", jar.toString(),
                "--spring.profiles.active=prod",
                "--server.port=" + port,
                "--server.servlet.context-path=" + CONTEXT_PATH,
                "--spring.datasource.url=" + MYSQL.getJdbcUrl(),
                "--spring.datasource.username=" + MYSQL.getUsername(),
                "--spring.datasource.password=" + MYSQL.getPassword())
                .redirectErrorStream(true)
                .redirectOutput(ProcessBuilder.Redirect.appendTo(log))
                .start();
        await("the app to accept connections (see " + log + ")")
                .atMost(Duration.ofMinutes(1))
                .failFast("the app exited, see " + log, () -> !app.isAlive())
                .ignoreExceptions()
                .until(() -> acceptsConnections(port));
        client = RestClient.create("http://localhost:" + port + CONTEXT_PATH);
    }

    private void stopApp() throws InterruptedException {
        app.destroy();

        assertThat(app.waitFor(30, TimeUnit.SECONDS)).as("the app stopped in time").isTrue();
        assertThat(app.exitValue()).isEqualTo(EXIT_AFTER_SIGTERM);
    }

    private static int freePort() throws IOException {
        try (ServerSocket socket = new ServerSocket(0)) {
            return socket.getLocalPort();
        }
    }

    private static boolean acceptsConnections(int port) throws IOException {
        try (Socket socket = new Socket("localhost", port)) {
            return socket.isConnected();
        }
    }

    private Long registerUser(String name, String surname) {
        Created user = client.post().uri("/v1/users").contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("name", name, "surname", surname))
                .retrieve().body(Created.class);
        assertThat(user).isNotNull();
        return user.id();
    }

    private Long createTask(Long userId) {
        Created task = client.post().uri("/v1/users/{userId}/tasks", userId)
                .header("Requesting-User-Id", String.valueOf(userId))
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("title", "Buy milk 🥛", "description", "2 bottles\nSemi-skimmed"))
                .retrieve().body(Created.class);
        assertThat(task).isNotNull();
        return task.id();
    }

    private void changeState(Long userId, Long taskId, String state) {
        client.patch().uri("/v1/users/{userId}/tasks/{taskId}", userId, taskId)
                .header("Requesting-User-Id", String.valueOf(userId))
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("state", state))
                .retrieve().toBodilessEntity();
    }

    private String listTasks(Long userId) {
        return client.get().uri("/v1/users/{userId}/tasks", userId)
                .header("Requesting-User-Id", String.valueOf(userId))
                .retrieve().body(String.class);
    }

    /** Every column of the user's row. */
    private static Map<String, Object> storedUser(JdbcTemplate jdbc, Long userId) {
        return jdbc.queryForMap("SELECT * FROM users WHERE id = ?", userId);
    }

    /** Every column of the user's task rows, oldest id first. */
    private static List<Map<String, Object>> storedTasks(JdbcTemplate jdbc, Long userId) {
        return jdbc.queryForList("SELECT * FROM tasks WHERE user_id = ? ORDER BY id", userId);
    }

    /** The only field these tests need of a created user or task. */
    private record Created(Long id) {
    }
}
