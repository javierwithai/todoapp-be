package com.javiermediavillavegas.todoapp.repository.task;

import com.javiermediavillavegas.todoapp.DatabaseTest;
import com.javiermediavillavegas.todoapp.domain.exception.InvalidTaskDetailsException;
import com.javiermediavillavegas.todoapp.domain.exception.OperationNotAllowedException;
import com.javiermediavillavegas.todoapp.domain.exception.UserNotFoundException;
import com.javiermediavillavegas.todoapp.domain.services.inports.CreateTask;
import com.zaxxer.hikari.HikariDataSource;
import java.sql.SQLException;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * A task creation that is refused before the user is looked up must not take a database connection (ARCHITECTURE.md,
 * SERVICES: connections are fetched lazily). The test's own transaction would hold the connection from its start if
 * connections were fetched eagerly, and would hold it from the first statement otherwise; so no statement may have run,
 * which is why this test saves nothing beforehand.
 */
@DatabaseTest
class TaskCreationConnectionsTest {

    @Autowired
    private CreateTask createTask;

    @Autowired
    private DataSource dataSource;

    @Test
    void takesNoConnectionWhenTheUserIsNotAllowed() throws SQLException {
        CreateTask.Input input = new CreateTask.Input(7L, 8L, "Buy milk", "Get milk");

        assertThatThrownBy(() -> createTask.create(input)).isInstanceOf(OperationNotAllowedException.class);

        assertThat(connectionsInUse()).isZero();
    }

    @Test
    void takesNoConnectionWhenTheValuesAreInvalid() throws SQLException {
        CreateTask.Input input = new CreateTask.Input(7L, 7L, " ", "Get milk");

        assertThatThrownBy(() -> createTask.create(input)).isInstanceOf(InvalidTaskDetailsException.class);

        assertThat(connectionsInUse()).isZero();
    }

    @Test
    void takesAConnectionWhenTheUserIsLookedUp() throws SQLException {
        CreateTask.Input input = new CreateTask.Input(99L, 99L, "Buy milk", "Get milk");

        assertThatThrownBy(() -> createTask.create(input)).isInstanceOf(UserNotFoundException.class);

        assertThat(connectionsInUse()).isOne();
    }

    private int connectionsInUse() throws SQLException {
        return dataSource.unwrap(HikariDataSource.class).getHikariPoolMXBean().getActiveConnections();
    }
}
