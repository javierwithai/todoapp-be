package com.javiermediavillavegas.todoapp.controller.adapter;

import com.javiermediavillavegas.todoapp.controller.dto.RegisterUserRequest;
import com.javiermediavillavegas.todoapp.controller.dto.RegisterUserResponse;
import com.javiermediavillavegas.todoapp.domain.model.User;
import com.javiermediavillavegas.todoapp.domain.services.inports.RegisterUser;
import org.springframework.stereotype.Component;

/** Maps between the registration DTOs and the domain. Values are passed on as the client sent them. */
@Component
public class RegisterUserAdapter {

    /** @param request a request already checked by RegisterUserRequestValidator, so nothing is missing */
    public RegisterUser.Input toInput(RegisterUserRequest request) {
        return new RegisterUser.Input(request.name(), request.surname());
    }

    public RegisterUserResponse toResponse(User user) {
        return new RegisterUserResponse(user.id(), user.name(), user.surname(), user.creationDate());
    }
}
