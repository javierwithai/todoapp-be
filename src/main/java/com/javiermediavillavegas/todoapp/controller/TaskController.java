package com.javiermediavillavegas.todoapp.controller;

import com.javiermediavillavegas.todoapp.controller.adapter.TaskAdapter;
import com.javiermediavillavegas.todoapp.controller.dto.ChangeTaskStateRequest;
import com.javiermediavillavegas.todoapp.controller.dto.CreateTaskRequest;
import com.javiermediavillavegas.todoapp.controller.dto.TaskResponse;
import com.javiermediavillavegas.todoapp.controller.validator.ChangeTaskStateRequestValidator;
import com.javiermediavillavegas.todoapp.controller.validator.CreateTaskRequestValidator;
import com.javiermediavillavegas.todoapp.domain.model.Task;
import com.javiermediavillavegas.todoapp.domain.services.inports.ChangeTaskState;
import com.javiermediavillavegas.todoapp.domain.services.inports.CreateTask;
import com.javiermediavillavegas.todoapp.domain.services.inports.ListTasks;
import com.javiermediavillavegas.todoapp.domain.services.inports.RetrieveTask;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.net.URI;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** The tasks of a user. */
@RestController
@RequestMapping("/v1/users/{userId}/tasks")
@Tag(name = "Tasks")
public class TaskController {

    private final CreateTaskRequestValidator validator;
    private final TaskAdapter taskAdapter;
    private final CreateTask createTask;
    private final RetrieveTask retrieveTask;
    private final ListTasks listTasks;
    private final ChangeTaskStateRequestValidator changeStateValidator;
    private final ChangeTaskState changeTaskState;

    public TaskController(
            CreateTaskRequestValidator validator,
            TaskAdapter taskAdapter,
            CreateTask createTask,
            RetrieveTask retrieveTask,
            ListTasks listTasks,
            ChangeTaskStateRequestValidator changeStateValidator,
            ChangeTaskState changeTaskState) {
        this.validator = validator;
        this.taskAdapter = taskAdapter;
        this.createTask = createTask;
        this.retrieveTask = retrieveTask;
        this.listTasks = listTasks;
        this.changeStateValidator = changeStateValidator;
        this.changeTaskState = changeTaskState;
    }

    @Operation(
            summary = "Create a task",
            description = "Creates a PENDING task for the user in the path, who must be the user in the "
                    + "Requesting-User-Id header. Title and description are trimmed; the title must then have 1 to "
                    + "100 characters and the description 1 to 1000. Control characters are not allowed, except line "
                    + "breaks and tabs in the description. Several tasks can have the same title and description.")
    @ApiResponse(
            responseCode = "201",
            description = "The task was created.",
            headers = @Header(
                    name = "Location",
                    description = "Path of the new task.",
                    schema = @Schema(type = "string", example = "/todo-app/v1/users/7/tasks/12")),
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = TaskResponse.class)))
    @ApiResponse(
            responseCode = "400",
            description = "Code VALIDATION_FAILED: the Requesting-User-Id header or the user id are missing or not "
                    + "numbers, the body cannot be read, or title or description are missing or break their rules. "
                    + "\"errors\" lists each problem with its field, code (REQUIRED, INVALID, MALFORMED or TOO_LONG) "
                    + "and message.",
            content = @Content(
                    mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(
            responseCode = "403",
            description = "Code OPERATION_NOT_ALLOWED: the requesting user is not the user in the path.",
            content = @Content(
                    mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(
            responseCode = "404",
            description = "Code USER_NOT_FOUND: the user does not exist.",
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
    public ResponseEntity<TaskResponse> create(
            @Parameter(description = "The user the task is created for.", example = "7")
            @PathVariable("userId") Long userId,
            @Parameter(description = "The user performing the request, filled in by the gateway.", example = "7")
            @RequestHeader("Requesting-User-Id") Long requestingUserId,
            @RequestBody CreateTaskRequest body,
            HttpServletRequest request) {
        validator.validate(body);
        Task task = createTask.create(taskAdapter.toCreateInput(requestingUserId, userId, body));
        // A path without scheme and host, so it stays right behind the gateway. It includes the context path.
        URI location = URI.create(request.getRequestURI() + "/" + task.id());
        return ResponseEntity.created(location).body(taskAdapter.toResponse(task));
    }

    @Operation(
            summary = "Retrieve a task",
            description = "Returns a task of the user in the path, who must be the user in the Requesting-User-Id "
                    + "header, whatever its state. It changes nothing.")
    @ApiResponse(
            responseCode = "200",
            description = "The task.",
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = TaskResponse.class)))
    @ApiResponse(
            responseCode = "400",
            description = "Code VALIDATION_FAILED: the Requesting-User-Id header, the user id or the task id are "
                    + "missing or not numbers. \"errors\" lists each problem with its field, code (REQUIRED or "
                    + "INVALID) and message.",
            content = @Content(
                    mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(
            responseCode = "403",
            description = "Code OPERATION_NOT_ALLOWED: the requesting user is not the user in the path. It is "
                    + "answered whether or not the task exists.",
            content = @Content(
                    mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(
            responseCode = "404",
            description = "Code USER_NOT_FOUND: the user does not exist. Or code TASK_NOT_FOUND: the task does not "
                    + "exist, or it belongs to another user. Both cases get exactly the same response on purpose, "
                    + "so that nobody can tell whether a task exists for someone else.",
            content = @Content(
                    mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(
            responseCode = "500",
            description = "Code INTERNAL_ERROR: an unexpected error. \"requestId\" identifies the request.",
            content = @Content(
                    mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetail.class)))
    @GetMapping("/{taskId}")
    public TaskResponse retrieve(
            @Parameter(description = "The user whose tasks are asked for.", example = "7")
            @PathVariable("userId") Long userId,
            @Parameter(description = "The task to retrieve.", example = "12")
            @PathVariable("taskId") Long taskId,
            @Parameter(description = "The user performing the request, filled in by the gateway.", example = "7")
            @RequestHeader("Requesting-User-Id") Long requestingUserId) {
        return taskAdapter.toResponse(
                retrieveTask.retrieve(taskAdapter.toRetrieveInput(requestingUserId, userId, taskId)));
    }

    @Operation(
            summary = "List the tasks of a user",
            description = "Returns every task of the user in the path, who must be the user in the Requesting-User-Id "
                    + "header, whatever its state, ordered by creation date, oldest first. It changes nothing.")
    @ApiResponse(
            responseCode = "200",
            description = "The tasks. The list is empty if the user has none.",
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    array = @ArraySchema(schema = @Schema(implementation = TaskResponse.class))))
    @ApiResponse(
            responseCode = "400",
            description = "Code VALIDATION_FAILED: the Requesting-User-Id header or the user id are missing or not "
                    + "numbers. \"errors\" lists each problem with its field, code (REQUIRED or INVALID) and message.",
            content = @Content(
                    mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(
            responseCode = "403",
            description = "Code OPERATION_NOT_ALLOWED: the requesting user is not the user in the path. It is "
                    + "answered whether or not the user exists.",
            content = @Content(
                    mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(
            responseCode = "404",
            description = "Code USER_NOT_FOUND: the user does not exist.",
            content = @Content(
                    mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(
            responseCode = "500",
            description = "Code INTERNAL_ERROR: an unexpected error. \"requestId\" identifies the request.",
            content = @Content(
                    mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetail.class)))
    @GetMapping
    public List<TaskResponse> list(
            @Parameter(description = "The user whose tasks are asked for.", example = "7")
            @PathVariable("userId") Long userId,
            @Parameter(description = "The user performing the request, filled in by the gateway.", example = "7")
            @RequestHeader("Requesting-User-Id") Long requestingUserId) {
        return listTasks.list(taskAdapter.toListInput(requestingUserId, userId)).stream()
                .map(taskAdapter::toResponse)
                .toList();
    }

    @Operation(
            summary = "Change the state of a task",
            description = "Changes the state of a task of the user in the path, who must be the user in the "
                    + "Requesting-User-Id header. A task goes from PENDING to IN_PROGRESS or COMPLETED, from "
                    + "IN_PROGRESS to COMPLETED, and from COMPLETED back to IN_PROGRESS. Completing it sets its "
                    + "completion date, and reopening it removes it. Asking for the state it is already in changes "
                    + "nothing.")
    @ApiResponse(
            responseCode = "200",
            description = "The task as it is afterwards.",
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = TaskResponse.class)))
    @ApiResponse(
            responseCode = "400",
            description = "Code VALIDATION_FAILED: the Requesting-User-Id header, the user id or the task id are "
                    + "missing or not numbers, the body cannot be read, or the state is missing or not one of PENDING, "
                    + "IN_PROGRESS or COMPLETED. \"errors\" lists each problem with its field, code (REQUIRED, INVALID "
                    + "or MALFORMED) and message.",
            content = @Content(
                    mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(
            responseCode = "403",
            description = "Code OPERATION_NOT_ALLOWED: the requesting user is not the user in the path. It is "
                    + "answered whether or not the task exists.",
            content = @Content(
                    mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(
            responseCode = "404",
            description = "Code USER_NOT_FOUND: the user does not exist. Or code TASK_NOT_FOUND: the task does not "
                    + "exist, or it belongs to another user. Both cases get exactly the same response on purpose, "
                    + "so that nobody can tell whether a task exists for someone else.",
            content = @Content(
                    mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(
            responseCode = "409",
            description = "Code ILLEGAL_STATE_TRANSITION: the task cannot go to that state from its current one, "
                    + "which only happens when asking to go back to PENDING.",
            content = @Content(
                    mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(
            responseCode = "500",
            description = "Code INTERNAL_ERROR: an unexpected error. \"requestId\" identifies the request.",
            content = @Content(
                    mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetail.class)))
    @PatchMapping("/{taskId}")
    public TaskResponse changeState(
            @Parameter(description = "The user whose task is changed.", example = "7")
            @PathVariable("userId") Long userId,
            @Parameter(description = "The task to change.", example = "12")
            @PathVariable("taskId") Long taskId,
            @Parameter(description = "The user performing the request, filled in by the gateway.", example = "7")
            @RequestHeader("Requesting-User-Id") Long requestingUserId,
            @RequestBody ChangeTaskStateRequest body) {
        changeStateValidator.validate(body);
        return taskAdapter.toResponse(changeTaskState.change(
                taskAdapter.toChangeStateInput(requestingUserId, userId, taskId, body)));
    }
}
