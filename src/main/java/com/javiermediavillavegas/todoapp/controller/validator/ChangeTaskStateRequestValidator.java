package com.javiermediavillavegas.todoapp.controller.validator;

import com.javiermediavillavegas.todoapp.controller.dto.ChangeTaskStateRequest;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Component;

/** Checks that a state change request can be read: the state is present (ARCHITECTURE.md, CONTROLLERS). */
@Component
public class ChangeTaskStateRequestValidator {

    /** @throws ValidationException if the state is missing */
    public void validate(ChangeTaskStateRequest request) {
        Objects.requireNonNull(request);
        if (request.state() == null) {
            throw new ValidationException(
                    List.of(new FieldViolation("state", FieldViolation.Code.REQUIRED, "State is required.")));
        }
    }
}
