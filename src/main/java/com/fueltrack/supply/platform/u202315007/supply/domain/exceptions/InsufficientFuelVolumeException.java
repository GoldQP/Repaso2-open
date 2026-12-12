package com.fueltrack.supply.platform.u202315007.supply.domain.exceptions;

import java.math.BigDecimal;

/**
 * Raised when the requested amount exceeds the available amount.
 *
 * @author Gonzalo
 */
public class InsufficientFuelVolumeException extends RuntimeException {

    public InsufficientFuelVolumeException(
            BigDecimal requestedAmount,
            BigDecimal availableAmount
    ) {
        super(
                "Requested amount %s exceeds available amount %s"
                        .formatted(requestedAmount, availableAmount)
        );
    }
}