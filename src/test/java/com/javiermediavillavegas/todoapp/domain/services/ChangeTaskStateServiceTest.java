package com.javiermediavillavegas.todoapp.domain.services;

import com.javiermediavillavegas.todoapp.domain.authorization.UserAuthorization;
import com.javiermediavillavegas.todoapp.domain.exception.IllegalStateTransitionException;
import com.javiermediavillavegas.todoapp.domain.exception.OperationNotAllowedException;
import com.javiermediavillavegas.todoapp.domain.exception.TaskNotFoundException;
import com.javiermediavillavegas.todoapp.domain.exception.TaskNotOwnedException;
import com.javiermediavillavegas.todoapp.domain.exception.UserNotFoundException;
import com.javiermediavillavegas.todoapp.domain.model.Task;
import com.javiermediavillavegas.todoapp.domain.model.TaskState;
import com.javiermediavillavegas.todoapp.domain.services.inports.ChangeTaskState.Input;
import com.javiermediavillavegas.todoapp.domain.services.inports.RetrieveTask;
import com.javiermediavillavegas.todoapp.domain.services.outports.TaskPersistence;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** Unit test of {@link ChangeTaskStateService}, with its dependencies mocked. */
class ChangeTaskStateServiceTest {

    private static final Instant CREATED = Instant.parse("2026-12-01T09:30:00Z");
    private static final Instant COMPLETED = Instant.parse("2026-12-02T18:45:00Z");
    private static final Instant NOW = Instant.parse("2026-12-09T10:00:00Z");

    private final Long taskId = 12L;

    private final UserAuthorization userAuthorization = mock(UserAuthorization.class);
    private final TaskPersistence taskPersistence = mock(TaskPersistence.class);
    private final RetrieveTask retrieveTask = mock(RetrieveTask.class);
    private final ChangeTaskStateService service = new ChangeTaskStateService(
            userAuthorization, taskPersistence, retrieveTask, Clock.fixed(NOW, ZoneOffset.UTC));

    @BeforeEach
    void savingReturnsTheTaskAsSaved() {
        when(taskPersistence.update(any())).then(returnsFirstArg());
    }

    @Test
    void startsAPendingTaskAndSavesIt() {
        givenTheTaskIsPending(taskId);

        Task changed = changeTo(taskId, TaskState.IN_PROGRESS);

        assertThat(changed).isEqualTo(taskInProgress(taskId));
        verify(taskPersistence).update(taskInProgress(taskId));
    }

    @Test
    void completesAPendingTaskAtTheMomentOfTheClockAndSavesIt() {
        givenTheTaskIsPending(taskId);

        Task changed = changeTo(taskId, TaskState.COMPLETED);

        assertThat(changed).isEqualTo(taskCompletedAt(taskId, NOW));
        verify(taskPersistence).update(taskCompletedAt(taskId, NOW));
    }

    @Test
    void completesATaskInProgressAtTheMomentOfTheClockAndSavesIt() {
        givenTheTaskIsInProgress(taskId);

        Task changed = changeTo(taskId, TaskState.COMPLETED);

        assertThat(changed).isEqualTo(taskCompletedAt(taskId, NOW));
        verify(taskPersistence).update(taskCompletedAt(taskId, NOW));
    }

    @Test
    void reopensACompletedTaskAndSavesItWithoutCompletionDate() {
        givenTheTaskIsCompleted(taskId);

        Task changed = changeTo(taskId, TaskState.IN_PROGRESS);

        assertThat(changed).isEqualTo(taskInProgress(taskId));
        verify(taskPersistence).update(taskInProgress(taskId));
    }

    @Test
    void savesNothingWhenAPendingTaskIsSetToPending() {
        givenTheTaskIsPending(taskId);

        Task changed = changeTo(taskId, TaskState.PENDING);

        assertThat(changed).isEqualTo(pendingTask(taskId));
        verifyNothingWasSaved();
    }

    @Test
    void savesNothingWhenATaskInProgressIsSetToInProgress() {
        givenTheTaskIsInProgress(taskId);

        Task changed = changeTo(taskId, TaskState.IN_PROGRESS);

        assertThat(changed).isEqualTo(taskInProgress(taskId));
        verifyNothingWasSaved();
    }

    @Test
    void savesNothingWhenACompletedTaskIsSetToCompleted() {
        givenTheTaskIsCompleted(taskId);

        Task changed = changeTo(taskId, TaskState.COMPLETED);

        assertThat(changed).isEqualTo(taskCompletedAt(taskId, COMPLETED));
        verifyNothingWasSaved();
    }

    @Test
    void rejectsSettingATaskInProgressBackToPending() {
        givenTheTaskIsInProgress(taskId);

        assertThatThrownBy(() -> changeTo(taskId, TaskState.PENDING))
                .isInstanceOfSatisfying(IllegalStateTransitionException.class, exception -> {
                    assertThat(exception.taskId()).isEqualTo(taskId);
                    assertThat(exception.from()).isEqualTo(TaskState.IN_PROGRESS);
                    assertThat(exception.to()).isEqualTo(TaskState.PENDING);
                });
        verifyNothingWasSaved();
    }

    @Test
    void rejectsSettingACompletedTaskBackToPending() {
        givenTheTaskIsCompleted(taskId);

        assertThatThrownBy(() -> changeTo(taskId, TaskState.PENDING))
                .isInstanceOfSatisfying(IllegalStateTransitionException.class, exception -> {
                    assertThat(exception.taskId()).isEqualTo(taskId);
                    assertThat(exception.from()).isEqualTo(TaskState.COMPLETED);
                    assertThat(exception.to()).isEqualTo(TaskState.PENDING);
                });
        verifyNothingWasSaved();
    }

    @Test
    void checksThePermissionThenLocksTheTaskAndThenRetrievesIt() {
        givenTheTaskIsPending(taskId);

        changeTo(taskId, TaskState.PENDING);

        InOrder order = inOrder(userAuthorization, taskPersistence, retrieveTask);
        order.verify(userAuthorization).requireSameUser(7L, 7L);
        order.verify(taskPersistence).lock(taskId);
        order.verify(retrieveTask).retrieve(new RetrieveTask.Input(7L, 7L, taskId));
    }

    @Test
    void refusesAUserWithoutPermissionBeforeLockingOrLookingAnythingUp() {
        OperationNotAllowedException refusal = new OperationNotAllowedException(7L, 8L);
        doThrow(refusal).when(userAuthorization).requireSameUser(7L, 8L);
        Input input = new Input(7L, 8L, taskId, TaskState.COMPLETED);

        assertThatThrownBy(() -> service.change(input)).isSameAs(refusal);

        verifyNoInteractions(taskPersistence, retrieveTask);
    }

    @Test
    void passesOnAMissingUserAndSavesNothing() {
        assertThatTheRefusalOfRetrievingIsPassedOn(new UserNotFoundException(7L));
    }

    @Test
    void passesOnAMissingTaskAndSavesNothing() {
        assertThatTheRefusalOfRetrievingIsPassedOn(new TaskNotFoundException(taskId));
    }

    @Test
    void passesOnATaskOfAnotherUserAndSavesNothing() {
        assertThatTheRefusalOfRetrievingIsPassedOn(new TaskNotOwnedException(taskId, 7L));
    }

    private void assertThatTheRefusalOfRetrievingIsPassedOn(RuntimeException refusal) {
        when(retrieveTask.retrieve(new RetrieveTask.Input(7L, 7L, taskId))).thenThrow(refusal);

        assertThatThrownBy(() -> changeTo(taskId, TaskState.COMPLETED)).isSameAs(refusal);

        verifyNothingWasSaved();
    }

    private void givenTheTaskIsPending(Long id) {
        givenThereIs(pendingTask(id));
    }

    private void givenTheTaskIsInProgress(Long id) {
        givenThereIs(taskInProgress(id));
    }

    private void givenTheTaskIsCompleted(Long id) {
        givenThereIs(taskCompletedAt(id, COMPLETED));
    }

    private void givenThereIs(Task task) {
        when(retrieveTask.retrieve(new RetrieveTask.Input(7L, 7L, task.id()))).thenReturn(task);
    }

    private Task changeTo(Long id, TaskState state) {
        return service.change(new Input(7L, 7L, id, state));
    }

    private void verifyNothingWasSaved() {
        verify(taskPersistence, never()).update(any());
    }

    private static Task pendingTask(Long id) {
        return task(id, TaskState.PENDING, null);
    }

    private static Task taskInProgress(Long id) {
        return task(id, TaskState.IN_PROGRESS, null);
    }

    private static Task taskCompletedAt(Long id, Instant completionDate) {
        return task(id, TaskState.COMPLETED, completionDate);
    }

    private static Task task(Long id, TaskState state, Instant completionDate) {
        return new Task(id, 7L, "Buy milk", "Get milk", state, CREATED, completionDate);
    }
}
