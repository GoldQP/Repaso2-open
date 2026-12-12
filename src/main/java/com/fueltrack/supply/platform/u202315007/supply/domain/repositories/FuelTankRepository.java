package com.fueltrack.supply.platform.u202315007.supply.domain.repositories;

import com.fueltrack.supply.platform.u202315007.supply.domain.model.aggregates.FuelTank;

import java.util.List;
import java.util.Optional;

/**
 * Defines persistence operations required by the FuelTank aggregate.
 *
 * @author Gonzalo
 */
public interface FuelTankRepository {

    Optional<FuelTank> findById(Long id);

    List<FuelTank> findAll();

    FuelTank save(FuelTank fuelTank);

    long count();
}