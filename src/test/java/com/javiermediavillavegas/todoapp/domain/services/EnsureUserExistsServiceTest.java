package com.javiermediavillavegas.todoapp.domain.services;

import com.javiermediavillavegas.todoapp.domain.exception.UserNotFoundException;
import com.javiermediavillavegas.todoapp.domain.services.outports.UserPersistence;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Unit test of {@link EnsureUserExistsService}, with the persistence OUT port mocked. */
class EnsureUserExistsServiceTest {

    private final UserPersistence userPersistence = mock(UserPersistence.class);
    private final EnsureUserExistsService service = new EnsureUserExistsService(userPersistence);

    @Test
    void letsAnExistingUserThrough() {
        when(userPersistence.exists(7L)).thenReturn(true);

        assertThatCode(() -> service.ensureExists(7L)).doesNotThrowAnyException();
    }

    @Test
    void refusesAUserThatDoesNotExist() {
        when(userPersistence.exists(99L)).thenReturn(false);

        assertThatThrownBy(() -> service.ensureExists(99L))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessage("User 99 does not exist");
    }

    @Test
    void rejectsANullUserId() {
        assertThatThrownBy(() -> service.ensureExists(null)).isInstanceOf(NullPointerException.class);
    }
}
