package com.fueltrack.supply.platform.u202315007.supply.domain.exceptions;

/**
 * Raised when concurrent requests try to modify the same fuel tank.
 *
 * @author Gonzalo
 */
public class ConcurrentFuelAllocationException extends RuntimeException {

    public ConcurrentFuelAllocationException(Long tankId) {
        super(
                "Fuel tank with id %d was modified by another allocation"
                        .formatted(tankId)
        );
    }

    public ConcurrentFuelAllocationException(
            Long tankId,
            Throwable cause
    ) {
        super(
                "Fuel tank with id %d was modified by another allocation"
                        .formatted(tankId),
                cause
        );
    }
}