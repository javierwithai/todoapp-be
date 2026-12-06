package com.javiermediavillavegas.todoapp.controller.validator;

import com.javiermediavillavegas.todoapp.controller.dto.CreateTaskRequest;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Component;

/**
 * Checks that a task creation request can be read: title and description are present (ARCHITECTURE.md, CONTROLLERS). It
 * does not judge their values (blank, length, characters): that belongs to the domain (TaskValidator).
 */
@Component
public class CreateTaskRequestValidator {

    /** @throws ValidationException listing every missing field, if any */
    public void validate(CreateTaskRequest request) {
        Objects.requireNonNull(request);
        List<FieldViolation> violations = new ArrayList<>();
        if (request.title() == null) {
            violations.add(new FieldViolation("title", FieldViolation.Code.REQUIRED, "Title is required."));
        }
        if (request.description() == null) {
            violations.add(
                    new FieldViolation("description", FieldViolation.Code.REQUIRED, "Description is required."));
        }
        if (!violations.isEmpty()) {
            throw new ValidationException(violations);
        }
    }
}
