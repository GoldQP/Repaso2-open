package com.example.platform.shared.interfaces.rest;

import com.example.platform.shared.application.result.ApplicationError;
import com.example.platform.shared.interfaces.rest.resources.ErrorResource;
import com.example.platform.shared.interfaces.rest.transform.ErrorResourceFromApplicationErrorAssembler;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Handles generic REST errors. Add domain-specific handlers in each project.
 *
 * @author Your Full Name
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResource> handleValidation(MethodArgumentNotValidException exception) {
        return ErrorResourceFromApplicationErrorAssembler.toResponse(
                ApplicationError.validationError("Request validation failed")
        );
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResource> handleUnreadable(HttpMessageNotReadableException exception) {
        return ErrorResourceFromApplicationErrorAssembler.toResponse(
                ApplicationError.validationError("Malformed request body")
        );
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResource> handleIllegalArgument(IllegalArgumentException exception) {
        return ErrorResourceFromApplicationErrorAssembler.toResponse(
                ApplicationError.validationError(exception.getMessage())
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResource> handleUnexpected(Exception exception) {
        return ErrorResourceFromApplicationErrorAssembler.toResponse(
                ApplicationError.unexpected("Unexpected request processing error")
        );
    }
}

