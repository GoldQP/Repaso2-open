package com.example.platform.shared.interfaces.rest.transform;

import com.example.platform.shared.application.result.ApplicationError;
import com.example.platform.shared.interfaces.rest.resources.ErrorResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;

/**
 * Maps application failures to HTTP error resources.
 *
 * @author Your Full Name
 */
public final class ErrorResourceFromApplicationErrorAssembler {

    private ErrorResourceFromApplicationErrorAssembler() { }

    public static ResponseEntity<ErrorResource> toResponse(ApplicationError error) {
        HttpStatusCode status = switch (error.code()) {
            case "VALIDATION_ERROR" -> HttpStatus.BAD_REQUEST;
            case "BUSINESS_RULE_VIOLATION" -> HttpStatusCode.valueOf(422);
            case String code when code.endsWith("_NOT_FOUND") -> HttpStatus.NOT_FOUND;
            case String code when code.endsWith("_CONFLICT") -> HttpStatus.CONFLICT;
            default -> HttpStatus.INTERNAL_SERVER_ERROR;
        };

        return ResponseEntity.status(status)
                .body(new ErrorResource(status.value(), error.message()));
    }
}

