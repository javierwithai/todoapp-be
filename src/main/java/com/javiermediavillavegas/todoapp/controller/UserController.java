package com.javiermediavillavegas.todoapp.controller;

import com.javiermediavillavegas.todoapp.controller.adapter.RegisterUserAdapter;
import com.javiermediavillavegas.todoapp.controller.dto.RegisterUserRequest;
import com.javiermediavillavegas.todoapp.controller.dto.RegisterUserResponse;
import com.javiermediavillavegas.todoapp.controller.validator.RegisterUserRequestValidator;
import com.javiermediavillavegas.todoapp.domain.model.User;
import com.javiermediavillavegas.todoapp.domain.services.inports.RegisterUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.net.URI;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** The users of the app. */
@RestController
@RequestMapping("/v1/users")
@Tag(name = "Users")
public class UserController {

    private final RegisterUserRequestValidator validator;
    private final RegisterUserAdapter adapter;
    private final RegisterUser registerUser;

    public UserController(
            RegisterUserRequestValidator validator, RegisterUserAdapter adapter, RegisterUser registerUser) {
        this.validator = validator;
        this.adapter = adapter;
        this.registerUser = registerUser;
    }

    /**
     * The only operation without a requesting user (the Requesting-User-Id header): whoever registers is not a user
     * yet.
     */
    @Operation(
            summary = "Register a user",
            description = "Does not need the Requesting-User-Id header. Name and surname are trimmed; each must then "
                    + "have 1 to 25 characters: letters of any language, spaces, hyphens, apostrophes and periods. "
                    + "Several users can have the same name and surname.")
    @ApiResponse(
            responseCode = "201",
            description = "The user was registered.",
            headers = @Header(
                    name = "Location",
                    description = "Path of the new user.",
                    schema = @Schema(type = "string", example = "/todo-app/v1/users/1")),
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = RegisterUserResponse.class)))
    @ApiResponse(
            responseCode = "400",
            description = "Code VALIDATION_FAILED: the body cannot be read, or name or surname are missing or break "
                    + "their rules. \"errors\" lists each problem with its field, code (REQUIRED, INVALID, MALFORMED "
                    + "or TOO_LONG) and message.",
            content = @Content(
                    mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(
            responseCode = "500",
            description = "Code INTERNAL_ERROR: an unexpected error. \"requestId\" identifies the request.",
            content = @Content(
                    mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetail.class)))
    @PostMapping
    public ResponseEntity<RegisterUserResponse> register(
            @RequestBody RegisterUserRequest body, HttpServletRequest request) {
        validator.validate(body);
        User user = registerUser.register(adapter.toInput(body));
        // A path without scheme and host, so it stays right behind the gateway. It includes the context path.
        URI location = URI.create(request.getRequestURI() + "/" + user.id());
        return ResponseEntity.created(location).body(adapter.toResponse(user));
    }
}
