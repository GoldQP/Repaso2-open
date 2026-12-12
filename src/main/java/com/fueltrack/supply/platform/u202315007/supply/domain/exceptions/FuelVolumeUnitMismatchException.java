package com.fueltrack.supply.platform.u202315007.supply.domain.exceptions;

/**
 * Raised when the requested unit differs from the tank unit.
 *
 * @author Gonzalo
 */
public class FuelVolumeUnitMismatchException extends RuntimeException {

    public FuelVolumeUnitMismatchException(
            String tankUnit,
            String requestedUnit
    ) {
        super(
                "Requested unit %s does not match tank unit %s"
                        .formatted(requestedUnit, tankUnit)
        );
    }
}