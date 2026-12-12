package com.fueltrack.supply.platform.u202315007.supply.interfaces.rest.transform;

import com.fueltrack.supply.platform.u202315007.shared.domain.model.valueobjects.FuelVolume;
import com.fueltrack.supply.platform.u202315007.supply.application.commands.CreateFuelAllocationCommand;
import com.fueltrack.supply.platform.u202315007.supply.interfaces.rest.resources.CreateFuelAllocationResource;
import com.fueltrack.supply.platform.u202315007.supply.interfaces.rest.resources.FuelVolumeResource;

/**
 * Converts a REST request into a fuel allocation command.
 *
 * @author Gonzalo
 */
public final class CreateFuelAllocationCommandFromResourceAssembler {

    private CreateFuelAllocationCommandFromResourceAssembler() {
    }

    public static CreateFuelAllocationCommand toCommandFromResource(
            CreateFuelAllocationResource resource
    ) {
        FuelVolumeResource volumeResource =
                resource.requestedVolume();

        FuelVolume requestedVolume = new FuelVolume(
                volumeResource.amount(),
                volumeResource.unit()
        );

        return new CreateFuelAllocationCommand(
                resource.tankId(),
                resource.customerCode(),
                requestedVolume,
                resource.requestedAt()
        );
    }
}