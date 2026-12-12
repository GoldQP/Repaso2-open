package com.fueltrack.supply.platform.u202315007.shared.domain.model.valueobjects;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Immutable value object representing an amount of fuel and its unit.
 *
 * @author Gonzalo
 */
public record FuelVolume(
        BigDecimal amount,
        VolumeUnit unit
) {

    private static final int MAX_INTEGER_DIGITS = 13;
    private static final int MAX_FRACTION_DIGITS = 2;

    public FuelVolume {
        Objects.requireNonNull(
                amount,
                "Fuel volume amount is required"
        );

        Objects.requireNonNull(
                unit,
                "Fuel volume unit is required"
        );

        if (amount.signum() < 0) {
            throw new IllegalArgumentException(
                    "Fuel volume amount cannot be negative"
            );
        }

        amount = normalize(amount);

        validateDecimalRepresentation(amount);
    }

    public FuelVolume subtract(FuelVolume other) {
        Objects.requireNonNull(
                other,
                "Fuel volume to subtract is required"
        );

        if (unit != other.unit) {
            throw new IllegalArgumentException(
                    "Fuel volumes must use the same unit"
            );
        }

        BigDecimal result = amount.subtract(other.amount);

        if (result.signum() < 0) {
            throw new IllegalArgumentException(
                    "Fuel volume subtraction cannot produce a negative result"
            );
        }

        return new FuelVolume(result, unit);
    }

    private static BigDecimal normalize(BigDecimal value) {
        BigDecimal normalized = value.stripTrailingZeros();

        if (normalized.scale() < 0) {
            normalized = normalized.setScale(0);
        }

        return normalized;
    }

    private static void validateDecimalRepresentation(
            BigDecimal value
    ) {
        int fractionDigits = Math.max(value.scale(), 0);
        int integerDigits = Math.max(
                value.precision() - value.scale(),
                0
        );

        if (fractionDigits > MAX_FRACTION_DIGITS) {
            throw new IllegalArgumentException(
                    "Fuel volume amount supports at most two decimal places"
            );
        }

        if (integerDigits > MAX_INTEGER_DIGITS) {
            throw new IllegalArgumentException(
                    "Fuel volume amount exceeds DECIMAL(15,2)"
            );
        }
    }
}