package com.javiermediavillavegas.todoapp.controller.dto;

import com.javiermediavillavegas.todoapp.domain.model.TaskState;
import io.swagger.v3.oas.annotations.media.Schema;

/** Body of PATCH /v1/users/{userId}/tasks/{taskId}: the state asked for. It can be missing (null). */
public record ChangeTaskStateRequest(
        @Schema(description = "The state asked for.", example = "COMPLETED") TaskState state) {
}
