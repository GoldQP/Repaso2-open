package com.fueltrack.supply.platform.u202315007.supply.interfaces.rest.transform;

import com.fueltrack.supply.platform.u202315007.shared.domain.model.valueobjects.FuelVolume;
import com.fueltrack.supply.platform.u202315007.supply.domain.model.aggregates.FuelTank;
import com.fueltrack.supply.platform.u202315007.supply.interfaces.rest.resources.FuelTankResource;
import com.fueltrack.supply.platform.u202315007.supply.interfaces.rest.resources.FuelVolumeResource;

/**
 * Converts a FuelTank aggregate into a REST resource.
 *
 * @author Gonzalo
 */
public final class FuelTankResourceFromEntityAssembler {

    private FuelTankResourceFromEntityAssembler() {
    }

    public static FuelTankResource toResourceFromEntity(
            FuelTank fuelTank
    ) {
        FuelVolume availableVolume =
                fuelTank.getAvailableVolume();

        FuelVolumeResource volumeResource =
                new FuelVolumeResource(
                        availableVolume.amount(),
                        availableVolume.unit()
                );

        return new FuelTankResource(
                fuelTank.getId(),
                fuelTank.getTankCode(),
                fuelTank.getLocationCode(),
                volumeResource,
                fuelTank.getActiveAllocationId(),
                fuelTank.calculateStatus()
        );
    }
}