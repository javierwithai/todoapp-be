package com.javiermediavillavegas.todoapp.controller.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;

/** A task, as the endpoints that create, retrieve, list and change tasks answer it. */
public record TaskResponse(
        @Schema(description = "Assigned by the app.", example = "12") Long id,
        @Schema(description = "The user the task belongs to.", example = "7") Long userId,
        @Schema(example = "Buy milk") String title,
        @Schema(example = "Get milk on the way home") String description,
        @Schema(description = "A new task is PENDING.", allowableValues = {"PENDING", "IN_PROGRESS", "COMPLETED"},
                example = "PENDING") String state,
        @Schema(description = "When the task was created, in UTC.", example = "2026-12-01T09:30:00.123456Z")
        Instant creationDate,
        @Schema(description = "When the task was completed, in UTC. Null unless the state is COMPLETED.",
                nullable = true, example = "null") Instant completionDate) {
}
