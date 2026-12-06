package com.javiermediavillavegas.todoapp.controller.dto;

/**
 * Body of POST /v1/users/{userId}/tasks: the title and description as the client sent them. Either can be missing
 * (null).
 */
public record CreateTaskRequest(String title, String description) {
}
