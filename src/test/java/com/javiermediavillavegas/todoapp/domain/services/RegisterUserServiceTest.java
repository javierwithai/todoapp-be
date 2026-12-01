package com.javiermediavillavegas.todoapp.domain.services;

import com.javiermediavillavegas.todoapp.domain.exception.InvalidUserDetailsException;
import com.javiermediavillavegas.todoapp.domain.exception.InvalidUserDetailsException.Violation;
import com.javiermediavillavegas.todoapp.domain.model.NewUser;
import com.javiermediavillavegas.todoapp.domain.model.User;
import com.javiermediavillavegas.todoapp.domain.services.inports.RegisterUser.Input;
import com.javiermediavillavegas.todoapp.domain.services.outports.UserPersistence;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

import static com.javiermediavillavegas.todoapp.domain.exception.InvalidUserDetailsException.Property.NAME;
import static com.javiermediavillavegas.todoapp.domain.exception.InvalidUserDetailsException.Reason.BLANK;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** Unit test of {@link RegisterUserService}, with the persistence OUT port mocked and a fixed clock. */
class RegisterUserServiceTest {

    private static final Instant NOW = Instant.parse("2026-12-01T09:30:00Z");

    private final UserPersistence userPersistence = mock(UserPersistence.class);
    private final RegisterUserService service =
            new RegisterUserService(userPersistence, Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    void savesTheUserWithTheCreationTimeFromTheClock() {
        service.register(new Input("Ada", "Lovelace"));

        verify(userPersistence).save(new NewUser("Ada", "Lovelace", NOW));
    }

    @Test
    void trimsTheNameAndSurnameBeforeSaving() {
        service.register(new Input("  Ada\t", " Lovelace  "));

        verify(userPersistence).save(new NewUser("Ada", "Lovelace", NOW));
    }

    @Test
    void trimsUnicodeWhitespaceToo() {
        String nameBetweenEmSpaces = " Ada ";

        service.register(new Input(nameBetweenEmSpaces, "Lovelace"));

        verify(userPersistence).save(new NewUser("Ada", "Lovelace", NOW));
    }

    @Test
    void validatesTheTrimmedValues() {
        String twentyFiveLettersBetweenSpaces = "  abcdefghijklmnopqrstuvwxy  ";

        service.register(new Input(twentyFiveLettersBetweenSpaces, "Lovelace"));

        verify(userPersistence).save(new NewUser("abcdefghijklmnopqrstuvwxy", "Lovelace", NOW));
    }

    @Test
    void returnsTheUserTheOutPortSaved() {
        User saved = new User(7L, "Ada", "Lovelace", NOW);
        when(userPersistence.save(any())).thenReturn(saved);

        User registered = service.register(new Input("Ada", "Lovelace"));

        assertThat(registered).isEqualTo(saved);
    }

    @Test
    void rejectsInvalidDetailsWithoutSavingAnything() {
        InvalidUserDetailsException exception = catchThrowableOfType(InvalidUserDetailsException.class,
                () -> service.register(new Input("   ", "Lovelace")));

        assertThat(exception).as("blank name should be rejected").isNotNull();
        assertThat(exception.violations()).containsExactly(new Violation(NAME, BLANK));
        verifyNoInteractions(userPersistence);
    }
}
