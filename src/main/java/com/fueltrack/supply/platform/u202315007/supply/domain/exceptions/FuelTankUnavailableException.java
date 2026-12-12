package com.fueltrack.supply.platform.u202315007.supply.domain.exceptions;

/**
 * Raised when a fuel tank cannot receive a new allocation.
 *
 * @author Gonzalo
 */
public class FuelTankUnavailableException extends RuntimeException {

    public FuelTankUnavailableException(Long tankId) {
        super("Fuel tank with id %d is unavailable".formatted(tankId));
    }
}