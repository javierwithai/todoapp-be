package com.javiermediavillavegas.todoapp.domain.services;

import com.javiermediavillavegas.todoapp.domain.authorization.UserAuthorization;
import com.javiermediavillavegas.todoapp.domain.exception.OperationNotAllowedException;
import com.javiermediavillavegas.todoapp.domain.exception.TaskNotFoundException;
import com.javiermediavillavegas.todoapp.domain.exception.TaskNotOwnedException;
import com.javiermediavillavegas.todoapp.domain.exception.UserNotFoundException;
import com.javiermediavillavegas.todoapp.domain.model.Task;
import com.javiermediavillavegas.todoapp.domain.model.TaskState;
import com.javiermediavillavegas.todoapp.domain.services.inports.EnsureUserExists;
import com.javiermediavillavegas.todoapp.domain.services.inports.RetrieveTask.Input;
import com.javiermediavillavegas.todoapp.domain.services.outports.TaskPersistence;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

/** Unit test of {@link RetrieveTaskService}, with its dependencies mocked. */
class RetrieveTaskServiceTest {

    private static final Instant CREATED = Instant.parse("2026-12-01T09:30:00Z");
    private static final Instant COMPLETED = Instant.parse("2026-12-02T18:45:00Z");
    private static final Task PENDING_TASK = new Task(12L, 7L, "Buy milk", "Get milk", TaskState.PENDING, CREATED, null);

    private final UserAuthorization userAuthorization = mock(UserAuthorization.class);
    private final EnsureUserExists ensureUserExists = mock(EnsureUserExists.class);
    private final TaskPersistence taskPersistence = mock(TaskPersistence.class);
    private final RetrieveTaskService service =
            new RetrieveTaskService(userAuthorization, ensureUserExists, taskPersistence);

    @Test
    void returnsTheTaskOfTheUser() {
        when(taskPersistence.find(12L)).thenReturn(Optional.of(PENDING_TASK));

        Task retrieved = service.retrieve(new Input(7L, 7L, 12L));

        assertThat(retrieved).isEqualTo(PENDING_TASK);
    }

    @Test
    void returnsACompletedTaskWithItsCompletionDate() {
        Task completed = new Task(12L, 7L, "Buy milk", "Get milk", TaskState.COMPLETED, CREATED, COMPLETED);
        when(taskPersistence.find(12L)).thenReturn(Optional.of(completed));

        Task retrieved = service.retrieve(new Input(7L, 7L, 12L));

        assertThat(retrieved).isEqualTo(completed);
    }

    @Test
    void looksTheTaskUpOnceAndDoesNotCheckTheUserWhenTheTaskIsTheirs() {
        when(taskPersistence.find(12L)).thenReturn(Optional.of(PENDING_TASK));

        service.retrieve(new Input(7L, 7L, 12L));

        verify(taskPersistence).find(12L);
        verifyNoMoreInteractions(taskPersistence);
        verifyNoInteractions(ensureUserExists);
    }

    @Test
    void checksThePermissionBeforeLookingTheTaskUp() {
        when(taskPersistence.find(12L)).thenReturn(Optional.of(PENDING_TASK));

        service.retrieve(new Input(7L, 7L, 12L));

        InOrder order = inOrder(userAuthorization, taskPersistence);
        order.verify(userAuthorization).requireSameUser(7L, 7L);
        order.verify(taskPersistence).find(12L);
    }

    @Test
    void refusesAUserWithoutPermissionBeforeLookingAnythingUp() {
        OperationNotAllowedException refusal = new OperationNotAllowedException(7L, 8L);
        doThrow(refusal).when(userAuthorization).requireSameUser(7L, 8L);

        assertThatThrownBy(() -> service.retrieve(new Input(7L, 8L, 12L))).isSameAs(refusal);

        verifyNoInteractions(taskPersistence, ensureUserExists);
    }

    @Test
    void failsWithTaskNotOwnedWhenTheTaskBelongsToAnotherUser() {
        Task ofAnotherUser = new Task(12L, 8L, "Buy milk", "Get milk", TaskState.PENDING, CREATED, null);
        when(taskPersistence.find(12L)).thenReturn(Optional.of(ofAnotherUser));

        assertThatThrownBy(() -> service.retrieve(new Input(7L, 7L, 12L)))
                .isInstanceOfSatisfying(TaskNotOwnedException.class, exception -> {
                    assertThat(exception.taskId()).isEqualTo(12L);
                    assertThat(exception.userId()).isEqualTo(7L);
                });
    }

    @Test
    void failsWithTaskNotFoundWhenThereIsNoTask() {
        when(taskPersistence.find(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.retrieve(new Input(7L, 7L, 404L)))
                .isInstanceOfSatisfying(TaskNotFoundException.class,
                        exception -> assertThat(exception.taskId()).isEqualTo(404L));
    }

    @Test
    void checksThatTheUserExistsOnlyAfterTheTaskWasNotTheirs() {
        Task ofAnotherUser = new Task(12L, 8L, "Buy milk", "Get milk", TaskState.PENDING, CREATED, null);
        when(taskPersistence.find(12L)).thenReturn(Optional.of(ofAnotherUser));

        Input input = new Input(7L, 7L, 12L);

        assertThatThrownBy(() -> service.retrieve(input)).isInstanceOf(TaskNotOwnedException.class);

        InOrder order = inOrder(taskPersistence, ensureUserExists);
        order.verify(taskPersistence).find(12L);
        order.verify(ensureUserExists).ensureExists(7L);
    }

    @Test
    void reportsAMissingUserInsteadOfTaskNotFound() {
        UserNotFoundException missingUser = new UserNotFoundException(99L);
        when(taskPersistence.find(12L)).thenReturn(Optional.empty());
        doThrow(missingUser).when(ensureUserExists).ensureExists(99L);

        assertThatThrownBy(() -> service.retrieve(new Input(99L, 99L, 12L))).isSameAs(missingUser);
    }

    @Test
    void reportsAMissingUserInsteadOfTaskNotOwned() {
        UserNotFoundException missingUser = new UserNotFoundException(99L);
        Task ofAnotherUser = new Task(12L, 8L, "Buy milk", "Get milk", TaskState.PENDING, CREATED, null);
        when(taskPersistence.find(12L)).thenReturn(Optional.of(ofAnotherUser));
        doThrow(missingUser).when(ensureUserExists).ensureExists(99L);

        assertThatThrownBy(() -> service.retrieve(new Input(99L, 99L, 12L))).isSameAs(missingUser);
    }
}
