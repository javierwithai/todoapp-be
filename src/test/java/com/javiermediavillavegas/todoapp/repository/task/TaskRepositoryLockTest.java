package com.javiermediavillavegas.todoapp.repository.task;

import com.javiermediavillavegas.todoapp.DatabaseTest;
import com.javiermediavillavegas.todoapp.domain.model.NewTask;
import com.javiermediavillavegas.todoapp.domain.model.NewUser;
import com.javiermediavillavegas.todoapp.domain.model.Task;
import com.javiermediavillavegas.todoapp.domain.model.TaskState;
import com.javiermediavillavegas.todoapp.repository.user.UserRepository;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.mysql.MySQLContainer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.awaitility.Awaitility.await;

/**
 * Tests of locking a task against the TestContainers MySQL. A lock is only seen between two transactions, on data both
 * can read, so unlike the other database tests these commit what they save and delete it afterwards.
 */
@DatabaseTest
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class TaskRepositoryLockTest {

    private static final Instant CREATED = Instant.parse("2026-12-01T09:30:00Z");
    private static final Instant COMPLETED = Instant.parse("2026-12-09T10:00:00Z");
    /** Only reached when a test is going to fail: no result depends on how fast anything runs. */
    private static final Duration PATIENCE = Duration.ofSeconds(10);

    @Autowired
    private TaskRepository repository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TransactionTemplate transaction;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private MySQLContainer mysql;

    private final ExecutorService otherThread = Executors.newSingleThreadExecutor();

    private Long userId;
    private Long taskId;

    @BeforeEach
    void commitAPendingTask() {
        userId = userRepository.save(new NewUser("Ada", "Lovelace", CREATED)).id();
        taskId = repository.save(new NewTask(userId, "Buy milk", "Get milk", CREATED)).id();
    }

    @AfterEach
    void deleteWhatWasCommitted() {
        otherThread.close();
        jdbc.update("DELETE FROM tasks WHERE id = ?", taskId);
        jdbc.update("DELETE FROM users WHERE id = ?", userId);
    }

    @Test
    void makesAnotherTransactionWaitToLockTheTaskUntilTheFirstOneEnds() {
        OtherTransaction second = transaction.execute(first -> {
            repository.lock(taskId);

            OtherTransaction other = lockAndReadInAnotherTransaction(taskId);

            awaitUntilWaitingForALock(other);
            return other;
        });

        awaitUntilNotWaitingForALock(second);
        assertThat(second.readTask()).succeedsWithin(PATIENCE);
    }

    @Test
    void letsTheWaitingTransactionSeeWhatTheFirstOneSaved() {
        OtherTransaction second = transaction.execute(first -> {
            repository.lock(taskId);
            OtherTransaction other = lockAndReadInAnotherTransaction(taskId);
            awaitUntilWaitingForALock(other);

            repository.update(completedTask(taskId));
            return other;
        });

        assertThat(second.readTask()).succeedsWithin(PATIENCE).isEqualTo(completedTask(taskId));
    }

    @Test
    void doesNothingWhenThereIsNoSuchTask() {
        Long missingTaskId = 1_000_000_000L;

        assertThatCode(() -> transaction.executeWithoutResult(status -> repository.lock(missingTaskId)))
                .doesNotThrowAnyException();
    }

    private OtherTransaction lockAndReadInAnotherTransaction(Long id) {
        CompletableFuture<Long> connectionId = new CompletableFuture<>();
        CompletableFuture<Task> readTask = CompletableFuture.supplyAsync(() -> transaction.execute(second -> {
            connectionId.complete(jdbc.queryForObject("SELECT CONNECTION_ID()", Long.class));
            repository.lock(id);
            return repository.find(id).orElseThrow();
        }), otherThread);
        return new OtherTransaction(connectionId.orTimeout(PATIENCE.toSeconds(), TimeUnit.SECONDS).join(), readTask);
    }

    private void awaitUntilWaitingForALock(OtherTransaction other) {
        await().atMost(PATIENCE).until(() -> isWaitingForALock(other));
    }

    private void awaitUntilNotWaitingForALock(OtherTransaction other) {
        await().atMost(PATIENCE).until(() -> !isWaitingForALock(other));
    }

    /** Asks MySQL for the state of the transaction. Only its administrator may see it. */
    private boolean isWaitingForALock(OtherTransaction other) {
        JdbcTemplate administrator = new JdbcTemplate(
                new DriverManagerDataSource(mysql.getJdbcUrl(), "root", mysql.getPassword()));
        Integer waiting = administrator.queryForObject(
                "SELECT COUNT(*) FROM information_schema.innodb_trx "
                        + "WHERE trx_mysql_thread_id = ? AND trx_state = 'LOCK WAIT'",
                Integer.class, other.connectionId());
        return Integer.valueOf(1).equals(waiting);
    }

    private Task completedTask(Long id) {
        return new Task(id, userId, "Buy milk", "Get milk", TaskState.COMPLETED, CREATED, COMPLETED);
    }

    /** A transaction running on another thread: how MySQL knows it, and the task it reads once it has the lock. */
    private record OtherTransaction(Long connectionId, CompletableFuture<Task> readTask) {
    }
}
