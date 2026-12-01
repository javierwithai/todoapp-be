package com.javiermediavillavegas.todoapp.controller.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;

/** Response of POST /v1/users: the user that was registered. */
public record RegisterUserResponse(
        @Schema(description = "Assigned by the app.", example = "1") Long id,
        @Schema(example = "Ada") String name,
        @Schema(example = "Lovelace") String surname,
        @Schema(description = "When the user was registered, in UTC.", example = "2026-12-01T09:30:00.123456Z")
        Instant creationDate) {
}
