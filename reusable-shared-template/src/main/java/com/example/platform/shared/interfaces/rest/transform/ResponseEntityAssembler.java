package com.example.platform.shared.interfaces.rest.transform;

import com.example.platform.shared.application.result.ApplicationError;
import com.example.platform.shared.application.result.Result;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;

import java.util.function.Function;

/**
 * Converts application results into HTTP responses.
 *
 * @author Your Full Name
 */
public final class ResponseEntityAssembler {

    private ResponseEntityAssembler() { }

    public static <T, R> ResponseEntity<?> toResponse(
            Result<T, ApplicationError> result,
            Function<T, R> successMapper,
            HttpStatusCode successStatus
    ) {
        return switch (result) {
            case Result.Success<T, ApplicationError> success ->
                    new ResponseEntity<>(successMapper.apply(success.value()), successStatus);
            case Result.Failure<T, ApplicationError> failure ->
                    ErrorResourceFromApplicationErrorAssembler.toResponse(failure.error());
        };
    }
}

