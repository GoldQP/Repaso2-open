package com.fueltrack.supply.platform.u202315007.supply.domain.repositories;

import com.fueltrack.supply.platform.u202315007.supply.domain.model.aggregates.FuelAllocation;

/**
 * Defines persistence operations required by the FuelAllocation aggregate.
 *
 * @author Gonzalo
 */
public interface FuelAllocationRepository {

    FuelAllocation save(FuelAllocation fuelAllocation);
}