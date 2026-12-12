package com.fueltrack.supply.platform.u202315007.shared.interfaces.rest.transform;

import com.fueltrack.supply.platform.u202315007.shared.application.result.ApplicationError;
import com.fueltrack.supply.platform.u202315007.shared.interfaces.rest.resources.ErrorResource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;

import java.text.MessageFormat;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

/**
 * Converts application errors into the error contract required by the API.
 *
 * @author Gonzalo
 */
public final class ErrorResourceFromApplicationErrorAssembler {

    private static final String MESSAGES_BASENAME = "messages";

    private ErrorResourceFromApplicationErrorAssembler() {
    }

    public static ResponseEntity<ErrorResource> toResponseFromApplicationError(
            ApplicationError error
    ) {
        HttpStatusCode status = toStatusFromErrorCode(error.code());
        String message = toLocalizedMessage(error);

        return ResponseEntity
                .status(status)
                .body(new ErrorResource(status.value(), message));
    }

    public static HttpStatusCode toStatusFromErrorCode(String errorCode) {
        return switch (errorCode) {
            case "VALIDATION_ERROR" -> HttpStatus.BAD_REQUEST;
            case "BUSINESS_RULE_VIOLATION" ->
                    HttpStatusCode.valueOf(422);
            case String code when code.endsWith("_NOT_FOUND") ->
                    HttpStatus.NOT_FOUND;
            case String code when code.endsWith("_CONFLICT") ->
                    HttpStatus.CONFLICT;
            default -> HttpStatus.INTERNAL_SERVER_ERROR;
        };
    }

    private static String toLocalizedMessage(ApplicationError error) {
        String key = switch (error.code()) {
            case "VALIDATION_ERROR" -> "error.validation.message";
            case "BUSINESS_RULE_VIOLATION" ->
                    "error.business-rule.message";
            case "FUEL_TANK_NOT_FOUND" ->
                    "error.fuel-tank-not-found.message";
            case "FUEL_TANK_CONFLICT" ->
                    "error.fuel-tank-conflict.message";
            case "UNEXPECTED_ERROR" -> "error.unexpected.message";
            default -> "error.generic.message";
        };

        Locale locale = LocaleContextHolder.getLocale();

        try {
            ResourceBundle bundle = ResourceBundle.getBundle(
                    MESSAGES_BASENAME,
                    locale
            );

            if (!bundle.containsKey(key)) {
                return error.message();
            }

            return MessageFormat.format(
                    bundle.getString(key),
                    error.details()
            );
        } catch (MissingResourceException exception) {
            return error.message();
        }
    }
}
