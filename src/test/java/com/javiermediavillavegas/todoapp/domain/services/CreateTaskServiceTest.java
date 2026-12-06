package com.javiermediavillavegas.todoapp.domain.services;

import com.javiermediavillavegas.todoapp.domain.authorization.UserAuthorization;
import com.javiermediavillavegas.todoapp.domain.exception.InvalidTaskDetailsException;
import com.javiermediavillavegas.todoapp.domain.exception.OperationNotAllowedException;
import com.javiermediavillavegas.todoapp.domain.exception.UserNotFoundException;
import com.javiermediavillavegas.todoapp.domain.model.NewTask;
import com.javiermediavillavegas.todoapp.domain.model.Task;
import com.javiermediavillavegas.todoapp.domain.model.TaskState;
import com.javiermediavillavegas.todoapp.domain.services.inports.CreateTask.Input;
import com.javiermediavillavegas.todoapp.domain.services.inports.EnsureUserExists;
import com.javiermediavillavegas.todoapp.domain.services.outports.TaskPersistence;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** Unit test of {@link CreateTaskService}, with its dependencies mocked and a fixed clock. */
class CreateTaskServiceTest {

    private static final Instant NOW = Instant.parse("2026-12-01T09:30:00Z");
    private static final NewTask NEW_TASK = new NewTask(7L, "Buy milk", "Get milk", NOW);

    private final UserAuthorization userAuthorization = mock(UserAuthorization.class);
    private final EnsureUserExists ensureUserExists = mock(EnsureUserExists.class);
    private final TaskPersistence taskPersistence = mock(TaskPersistence.class);
    private final CreateTaskService service = new CreateTaskService(
            userAuthorization, ensureUserExists, taskPersistence, Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    void savesTheTaskForTheUserWithTheCreationTimeFromTheClock() {
        service.create(new Input(7L, 7L, "Buy milk", "Get milk"));

        verify(taskPersistence).save(NEW_TASK);
    }

    @Test
    void trimsTheTitleAndDescriptionBeforeSaving() {
        service.create(new Input(7L, 7L, "  Buy milk\t", " Get milk\n"));

        verify(taskPersistence).save(NEW_TASK);
    }

    @Test
    void returnsTheSavedTask() {
        Task saved = new Task(12L, 7L, "Buy milk", "Get milk", TaskState.PENDING, NOW, null);
        when(taskPersistence.save(NEW_TASK)).thenReturn(saved);

        Task created = service.create(new Input(7L, 7L, "Buy milk", "Get milk"));

        assertThat(created).isEqualTo(saved);
    }

    @Test
    void checksThePermissionAndThatTheUserExistsBeforeSaving() {
        service.create(new Input(7L, 7L, "Buy milk", "Get milk"));

        InOrder order = inOrder(userAuthorization, ensureUserExists, taskPersistence);
        order.verify(userAuthorization).requireSameUser(7L, 7L);
        order.verify(ensureUserExists).ensureExists(7L);
        order.verify(taskPersistence).save(NEW_TASK);
    }

    @Test
    void refusesAUserWithoutPermissionBeforeLookingAtTheValues() {
        OperationNotAllowedException refusal = new OperationNotAllowedException(7L, 8L);
        doThrow(refusal).when(userAuthorization).requireSameUser(7L, 8L);

        assertThatThrownBy(() -> service.create(new Input(7L, 8L, "", "Get milk"))).isSameAs(refusal);
        verifyNoInteractions(ensureUserExists, taskPersistence);
    }

    @Test
    void refusesInvalidValuesWithoutLookingUpTheUser() {
        Input blankTitle = new Input(99L, 99L, " ", "Get milk");

        assertThatThrownBy(() -> service.create(blankTitle)).isInstanceOf(InvalidTaskDetailsException.class);
        verifyNoInteractions(ensureUserExists, taskPersistence);
    }

    @Test
    void savesNothingForAUserThatDoesNotExist() {
        UserNotFoundException refusal = new UserNotFoundException(99L);
        doThrow(refusal).when(ensureUserExists).ensureExists(99L);

        assertThatThrownBy(() -> service.create(new Input(99L, 99L, "Buy milk", "Get milk"))).isSameAs(refusal);
        verifyNoInteractions(taskPersistence);
    }
}
