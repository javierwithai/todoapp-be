package com.javiermediavillavegas.todoapp.controller.dto;

/** Body of POST /v1/users: the name and surname as the client sent them. Either can be missing (null). */
public record RegisterUserRequest(String name, String surname) {
}
