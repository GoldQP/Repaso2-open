package com.fueltrack.supply.platform.u202315007.supply.interfaces.rest.transform;

import com.fueltrack.supply.platform.u202315007.shared.domain.model.valueobjects.FuelVolume;
import com.fueltrack.supply.platform.u202315007.supply.domain.model.aggregates.FuelAllocation;
import com.fueltrack.supply.platform.u202315007.supply.interfaces.rest.resources.FuelAllocationResource;
import com.fueltrack.supply.platform.u202315007.supply.interfaces.rest.resources.FuelVolumeResource;

/**
 * Converts a FuelAllocation aggregate into a REST resource.
 *
 * @author Gonzalo
 */
public final class FuelAllocationResourceFromEntityAssembler {

    private FuelAllocationResourceFromEntityAssembler() {
    }

    public static FuelAllocationResource toResourceFromEntity(
            FuelAllocation fuelAllocation
    ) {
        FuelVolume requestedVolume =
                fuelAllocation.getRequestedVolume();

        FuelVolumeResource volumeResource =
                new FuelVolumeResource(
                        requestedVolume.amount(),
                        requestedVolume.unit()
                );

        return new FuelAllocationResource(
                fuelAllocation.getId(),
                fuelAllocation.getTankId(),
                fuelAllocation.getCustomerCode(),
                volumeResource,
                fuelAllocation.getRequestedAt(),
                fuelAllocation.getAllocationStatus()
        );
    }
}
