package com.fueltrack.supply.platform.u202315007.supply.interfaces.rest.resources;

import com.fueltrack.supply.platform.u202315007.supply.domain.model.enums.TankStatus;

/**
 * REST representation of a fuel tank.
 *
 * @author Gonzalo
 */
public record FuelTankResource(
        Long id,
        String tankCode,
        String locationCode,
        FuelVolumeResource availableVolume,
        Long activeAllocationId,
        TankStatus tankStatus
) {
}