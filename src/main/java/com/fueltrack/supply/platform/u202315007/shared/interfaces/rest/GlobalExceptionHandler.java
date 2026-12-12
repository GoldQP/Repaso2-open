package com.fueltrack.supply.platform.u202315007.shared.interfaces.rest;

import com.fueltrack.supply.platform.u202315007.shared.application.result.ApplicationError;
import com.fueltrack.supply.platform.u202315007.shared.interfaces.rest.resources.ErrorResource;
import com.fueltrack.supply.platform.u202315007.shared.interfaces.rest.transform.ErrorResourceFromApplicationErrorAssembler;
import com.fueltrack.supply.platform.u202315007.supply.domain.exceptions.ConcurrentFuelAllocationException;
import com.fueltrack.supply.platform.u202315007.supply.domain.exceptions.FuelTankNotFoundException;
import com.fueltrack.supply.platform.u202315007.supply.domain.exceptions.FuelTankUnavailableException;
import com.fueltrack.supply.platform.u202315007.supply.domain.exceptions.FuelVolumeUnitMismatchException;
import com.fueltrack.supply.platform.u202315007.supply.domain.exceptions.InsufficientFuelVolumeException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Translates application and domain failures into REST responses.
 *
 * @author Gonzalo
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResource>
    handleMethodArgumentNotValid(
            MethodArgumentNotValidException exception
    ) {
        String details = exception
                .getBindingResult()
                .getFieldErrors()
                .stream()
                .map(
                error -> "%s: %s".formatted(
                    error.getField(),
                    error.getDefaultMessage() == null
                            ? "Invalid value"
                            : error.getDefaultMessage()
                )
                )
            .reduce((first, second) -> first + "; " + second)
            .orElse("Request validation failed");

        ApplicationError error =
                ApplicationError.validationError(
                        "request body",
                        details
                );

        return ErrorResourceFromApplicationErrorAssembler
            .toResponseFromApplicationError(error);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResource>
    handleHttpMessageNotReadable(
            HttpMessageNotReadableException exception
    ) {
        ApplicationError error =
                ApplicationError.validationError(
                        "request body",
                        "The request body is malformed or contains an unsupported value"
                );

        return ErrorResourceFromApplicationErrorAssembler
                .toResponseFromApplicationError(error);
    }

    @ExceptionHandler(FuelTankNotFoundException.class)
    public ResponseEntity<ErrorResource>
    handleFuelTankNotFound(
            FuelTankNotFoundException exception
    ) {
        ApplicationError error =
                ApplicationError.notFound(
                        "FUEL_TANK",
                        exception.getMessage()
                );

        return ErrorResourceFromApplicationErrorAssembler
                .toResponseFromApplicationError(error);
    }

    @ExceptionHandler({
            FuelTankUnavailableException.class,
            FuelVolumeUnitMismatchException.class,
            ConcurrentFuelAllocationException.class
    })
    public ResponseEntity<ErrorResource>
    handleFuelTankConflict(
            RuntimeException exception
    ) {
        ApplicationError error =
                ApplicationError.conflict(
                        "FUEL_TANK",
                        exception.getMessage()
                );

        return ErrorResourceFromApplicationErrorAssembler
                .toResponseFromApplicationError(error);
    }

    @ExceptionHandler(
            InsufficientFuelVolumeException.class
    )
    public ResponseEntity<ErrorResource>
    handleInsufficientFuelVolume(
            InsufficientFuelVolumeException exception
    ) {
        ApplicationError error =
                ApplicationError.businessRuleViolation(
                        "AVAILABLE_VOLUME",
                        exception.getMessage()
                );

        return ErrorResourceFromApplicationErrorAssembler
                .toResponseFromApplicationError(error);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResource>
    handleIllegalArgument(
            IllegalArgumentException exception
    ) {
        ApplicationError error =
                ApplicationError.validationError(
                        "request",
                        exception.getMessage()
                );

        return ErrorResourceFromApplicationErrorAssembler
                .toResponseFromApplicationError(error);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorResource>
    handleUnexpectedRuntimeException(
            RuntimeException exception
    ) {
        ApplicationError error =
                ApplicationError.unexpected(
                        "request processing",
                        exception.getMessage() == null
                                ? "An unexpected error occurred"
                                : exception.getMessage()
                );

        return ErrorResourceFromApplicationErrorAssembler
                .toResponseFromApplicationError(error);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResource>
    handleUnexpectedException(Exception exception) {
        ApplicationError error =
                ApplicationError.unexpected(
                        "request processing",
                        exception.getMessage() == null
                                ? "An unexpected error occurred"
                                : exception.getMessage()
                );

        return ErrorResourceFromApplicationErrorAssembler
                .toResponseFromApplicationError(error);
    }
}
