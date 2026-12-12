package com.example.platform.shared.application.result;

/**
 * Describes an application failure independently of HTTP.
 *
 * @author Your Full Name
 */
public record ApplicationError(String code, String message, String details) {

    public static ApplicationError validationError(String details) {
        return new ApplicationError("VALIDATION_ERROR", "Invalid request", details);
    }

    public static ApplicationError notFound(String resource, String details) {
        return new ApplicationError(resource.toUpperCase() + "_NOT_FOUND", "Resource not found", details);
    }

    public static ApplicationError conflict(String resource, String details) {
        return new ApplicationError(resource.toUpperCase() + "_CONFLICT", "Conflict", details);
    }

    public static ApplicationError businessRuleViolation(String details) {
        return new ApplicationError("BUSINESS_RULE_VIOLATION", "Business rule violation", details);
    }

    public static ApplicationError unexpected(String details) {
        return new ApplicationError("UNEXPECTED_ERROR", "Unexpected error", details);
    }
}

