package com.fueltrack.supply.platform.u202315007.supply.application.queryservices;

import com.fueltrack.supply.platform.u202315007.supply.application.queries.GetAllFuelTanksQuery;
import com.fueltrack.supply.platform.u202315007.supply.domain.model.aggregates.FuelTank;

import java.util.List;

/**
 * Defines the query operations available for fuel tanks.
 *
 * @author Gonzalo
 */
public interface FuelTankQueryService {

    List<FuelTank> handle(GetAllFuelTanksQuery query);
}