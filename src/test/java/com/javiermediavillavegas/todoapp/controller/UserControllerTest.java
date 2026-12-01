package com.javiermediavillavegas.todoapp.controller;

import com.javiermediavillavegas.todoapp.controller.adapter.RegisterUserAdapter;
import com.javiermediavillavegas.todoapp.controller.validator.RegisterUserRequestValidator;
import com.javiermediavillavegas.todoapp.domain.exception.InvalidUserDetailsException;
import com.javiermediavillavegas.todoapp.domain.exception.InvalidUserDetailsException.Violation;
import com.javiermediavillavegas.todoapp.domain.model.User;
import com.javiermediavillavegas.todoapp.domain.services.inports.RegisterUser;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

import static com.javiermediavillavegas.todoapp.domain.exception.InvalidUserDetailsException.Property.NAME;
import static com.javiermediavillavegas.todoapp.domain.exception.InvalidUserDetailsException.Property.SURNAME;
import static com.javiermediavillavegas.todoapp.domain.exception.InvalidUserDetailsException.Reason.BLANK;
import static com.javiermediavillavegas.todoapp.domain.exception.InvalidUserDetailsException.Reason.TOO_LONG;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Slice test of {@code POST /v1/users}, with the {@link RegisterUser} IN port mocked. Its tests run one after another
 * because they share that mock: in parallel, one test's stubbing would answer another's request.
 */
@WebMvcTest(UserController.class)
@Import({RegisterUserRequestValidator.class, RegisterUserAdapter.class})
@Execution(ExecutionMode.SAME_THREAD)
class UserControllerTest {

    private static final User ADA = new User(7L, "Ada", "Lovelace", Instant.parse("2026-12-01T09:30:00.123456Z"));

    @Autowired
    private MockMvcTester mvc;

    @MockitoBean
    private RegisterUser registerUser;

    @Test
    void registersAUserAndReturnsIt() {
        when(registerUser.register(any())).thenReturn(ADA);

        assertThat(register("""
                { "name": "Ada", "surname": "Lovelace" }
                """))
                .hasStatus(201)
                .hasContentType(MediaType.APPLICATION_JSON)
                .bodyJson().isStrictlyEqualTo("""
                        {
                          "id": 7,
                          "name": "Ada",
                          "surname": "Lovelace",
                          "creationDate": "2026-12-01T09:30:00.123456Z"
                        }
                        """);
    }

    @Test
    void pointsToTheNewUserInTheLocationHeaderIncludingTheContextPath() {
        when(registerUser.register(any())).thenReturn(ADA);

        MvcTestResult result = mvc.post().uri("/todo-app/v1/users").contextPath("/todo-app")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        { "name": "Ada", "surname": "Lovelace" }
                        """)
                .exchange();

        assertThat(result).hasStatus(201).hasHeader("Location", "/todo-app/v1/users/7");
    }

    @Test
    void passesTheValuesOnAsTheClientSentThem() {
        when(registerUser.register(any())).thenReturn(ADA);

        assertThat(register("""
                { "name": "  Ada ", "surname": "Lovelace" }
                """)).hasStatus(201);

        verify(registerUser).register(new RegisterUser.Input("  Ada ", "Lovelace"));
    }

    @Test
    void doesNotNeedARequestingUser() {
        when(registerUser.register(any())).thenReturn(ADA);

        MvcTestResult result = register("""
                { "name": "Ada", "surname": "Lovelace" }
                """);

        assertThat(result.getRequest().getHeader("Requesting-User-Id")).isNull();
        assertThat(result).hasStatus(201);
    }

    @Test
    void reportsEveryMissingFieldWithoutRegisteringAnything() {
        assertThat(register("{}"))
                .hasStatus(400)
                .hasContentType(MediaType.APPLICATION_PROBLEM_JSON)
                .bodyJson().isLenientlyEqualTo("""
                        {
                          "code": "VALIDATION_FAILED",
                          "errors": [
                            { "field": "name", "code": "REQUIRED", "message": "Name is required." },
                            { "field": "surname", "code": "REQUIRED", "message": "Surname is required." }
                          ]
                        }
                        """);
        verifyNoInteractions(registerUser);
    }

    @Test
    void reportsTheValuesTheDomainRejects() {
        when(registerUser.register(any())).thenThrow(new InvalidUserDetailsException(
                List.of(new Violation(NAME, BLANK), new Violation(SURNAME, TOO_LONG)), 25));

        assertThat(register("""
                { "name": " ", "surname": "abcdefghijklmnopqrstuvwxyz" }
                """))
                .hasStatus(400)
                .hasContentType(MediaType.APPLICATION_PROBLEM_JSON)
                .bodyJson().isLenientlyEqualTo("""
                        {
                          "code": "VALIDATION_FAILED",
                          "errors": [
                            { "field": "name", "code": "REQUIRED", "message": "Must not be blank." },
                            { "field": "surname", "code": "TOO_LONG", "message": "Must be at most 25 characters." }
                          ]
                        }
                        """);
    }

    private MvcTestResult register(String body) {
        return mvc.post().uri("/v1/users").contentType(MediaType.APPLICATION_JSON).content(body).exchange();
    }
}
