package com.javiermediavillavegas.todoapp.controller.validator;

import com.javiermediavillavegas.todoapp.controller.dto.RegisterUserRequest;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Component;

/**
 * Checks that a registration request can be read: name and surname are present (ARCHITECTURE.md, CONTROLLERS). It
 * does not judge their values (blank, length, characters): that belongs to the domain (UserValidator).
 */
@Component
public class RegisterUserRequestValidator {

    /** @throws ValidationException listing every missing field, if any */
    public void validate(RegisterUserRequest request) {
        Objects.requireNonNull(request);
        List<FieldViolation> violations = new ArrayList<>();
        if (request.name() == null) {
            violations.add(new FieldViolation("name", FieldViolation.Code.REQUIRED, "Name is required."));
        }
        if (request.surname() == null) {
            violations.add(new FieldViolation("surname", FieldViolation.Code.REQUIRED, "Surname is required."));
        }
        if (!violations.isEmpty()) {
            throw new ValidationException(violations);
        }
    }
}
