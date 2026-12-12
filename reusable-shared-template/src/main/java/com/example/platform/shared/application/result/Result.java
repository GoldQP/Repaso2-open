package com.example.platform.shared.application.result;

import java.util.function.Function;

/**
 * Represents either a successful value or an application failure.
 *
 * @author Your Full Name
 */
public sealed interface Result<T, E> {

    record Success<T, E>(T value) implements Result<T, E> { }
    record Failure<T, E>(E error) implements Result<T, E> { }

    static <T, E> Result<T, E> success(T value) {
        return new Success<>(value);
    }

    static <T, E> Result<T, E> failure(E error) {
        return new Failure<>(error);
    }

    default <R> Result<R, E> map(Function<T, R> mapper) {
        return switch (this) {
            case Success<T, E> success -> Result.success(mapper.apply(success.value()));
            case Failure<T, E> failure -> Result.failure(failure.error());
        };
    }
}

