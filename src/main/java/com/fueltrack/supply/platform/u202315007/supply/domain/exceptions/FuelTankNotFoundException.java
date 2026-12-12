package com.fueltrack.supply.platform.u202315007.supply.domain.exceptions;

/**
 * Raised when a requested fuel tank does not exist.
 *
 * @author Gonzalo
 */
public class FuelTankNotFoundException extends RuntimeException {

    public FuelTankNotFoundException(Long tankId) {
        super("Fuel tank with id %d was not found".formatted(tankId));
    }
}