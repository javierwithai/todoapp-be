package com.javiermediavillavegas.todoapp.domain.services;

import com.javiermediavillavegas.todoapp.domain.authorization.UserAuthorization;
import com.javiermediavillavegas.todoapp.domain.exception.OperationNotAllowedException;
import com.javiermediavillavegas.todoapp.domain.exception.UserNotFoundException;
import com.javiermediavillavegas.todoapp.domain.model.Task;
import com.javiermediavillavegas.todoapp.domain.model.TaskState;
import com.javiermediavillavegas.todoapp.domain.services.inports.EnsureUserExists;
import com.javiermediavillavegas.todoapp.domain.services.inports.ListTasks.Input;
import com.javiermediavillavegas.todoapp.domain.services.outports.TaskPersistence;
import java.time.Instant;
import java.util.List;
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

/** Unit test of {@link ListTasksService}, with its dependencies mocked. */
class ListTasksServiceTest {

    private static final Instant CREATED = Instant.parse("2026-12-01T09:30:00Z");
    private static final Instant COMPLETED = Instant.parse("2026-12-02T18:45:00Z");
    private static final Task PENDING_TASK = new Task(12L, 7L, "Buy milk", "Get milk", TaskState.PENDING, CREATED, null);
    private static final Task COMPLETED_TASK =
            new Task(15L, 7L, "Pay rent", "Before the 5th", TaskState.COMPLETED, CREATED.plusSeconds(60), COMPLETED);

    private final UserAuthorization userAuthorization = mock(UserAuthorization.class);
    private final EnsureUserExists ensureUserExists = mock(EnsureUserExists.class);
    private final TaskPersistence taskPersistence = mock(TaskPersistence.class);
    private final ListTasksService service = new ListTasksService(userAuthorization, ensureUserExists, taskPersistence);

    @Test
    void returnsTheTasksOfTheUserInAnyStateInTheOrderTheyAreFound() {
        when(taskPersistence.findByUserId(7L)).thenReturn(List.of(PENDING_TASK, COMPLETED_TASK));

        List<Task> tasks = service.list(new Input(7L, 7L));

        assertThat(tasks).containsExactly(PENDING_TASK, COMPLETED_TASK);
    }

    @Test
    void looksTheTasksUpOnceAndDoesNotCheckTheUserWhenThereAreTasks() {
        when(taskPersistence.findByUserId(7L)).thenReturn(List.of(PENDING_TASK));

        service.list(new Input(7L, 7L));

        verify(taskPersistence).findByUserId(7L);
        verifyNoMoreInteractions(taskPersistence);
        verifyNoInteractions(ensureUserExists);
    }

    @Test
    void checksThePermissionBeforeLookingTheTasksUp() {
        when(taskPersistence.findByUserId(7L)).thenReturn(List.of(PENDING_TASK));

        service.list(new Input(7L, 7L));

        InOrder order = inOrder(userAuthorization, taskPersistence);
        order.verify(userAuthorization).requireSameUser(7L, 7L);
        order.verify(taskPersistence).findByUserId(7L);
    }

    @Test
    void refusesAUserWithoutPermissionBeforeLookingAnythingUp() {
        OperationNotAllowedException refusal = new OperationNotAllowedException(7L, 8L);
        doThrow(refusal).when(userAuthorization).requireSameUser(7L, 8L);

        assertThatThrownBy(() -> service.list(new Input(7L, 8L))).isSameAs(refusal);

        verifyNoInteractions(taskPersistence, ensureUserExists);
    }

    @Test
    void returnsAnEmptyListWhenTheUserExistsAndHasNoTasks() {
        when(taskPersistence.findByUserId(7L)).thenReturn(List.of());

        List<Task> tasks = service.list(new Input(7L, 7L));

        assertThat(tasks).isEmpty();
    }

    @Test
    void checksThatTheUserExistsOnlyAfterFindingNoTasks() {
        when(taskPersistence.findByUserId(7L)).thenReturn(List.of());

        service.list(new Input(7L, 7L));

        InOrder order = inOrder(taskPersistence, ensureUserExists);
        order.verify(taskPersistence).findByUserId(7L);
        order.verify(ensureUserExists).ensureExists(7L);
    }

    @Test
    void reportsAMissingUserWhenThereAreNoTasks() {
        UserNotFoundException missingUser = new UserNotFoundException(99L);
        when(taskPersistence.findByUserId(99L)).thenReturn(List.of());
        doThrow(missingUser).when(ensureUserExists).ensureExists(99L);

        assertThatThrownBy(() -> service.list(new Input(99L, 99L))).isSameAs(missingUser);
    }
}
