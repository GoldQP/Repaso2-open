package com.fueltrack.supply.platform.u202315007.supply.application.commandservices;

import com.fueltrack.supply.platform.u202315007.shared.application.result.ApplicationError;
import com.fueltrack.supply.platform.u202315007.shared.application.result.Result;
import com.fueltrack.supply.platform.u202315007.supply.application.commands.CreateFuelAllocationCommand;
import com.fueltrack.supply.platform.u202315007.supply.domain.model.aggregates.FuelAllocation;

/**
 * Defines the command operations available for fuel allocations.
 *
 * @author Gonzalo
 */
public interface FuelAllocationCommandService {

    Result<FuelAllocation, ApplicationError> handle(
            CreateFuelAllocationCommand command
    );
}