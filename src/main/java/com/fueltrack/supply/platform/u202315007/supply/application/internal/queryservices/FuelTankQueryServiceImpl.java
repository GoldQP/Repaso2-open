package com.fueltrack.supply.platform.u202315007.supply.application.internal.queryservices;

import com.fueltrack.supply.platform.u202315007.supply.application.queries.GetAllFuelTanksQuery;
import com.fueltrack.supply.platform.u202315007.supply.application.queryservices.FuelTankQueryService;
import com.fueltrack.supply.platform.u202315007.supply.domain.model.aggregates.FuelTank;
import com.fueltrack.supply.platform.u202315007.supply.domain.repositories.FuelTankRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Handles fuel tank queries.
 *
 * @author Gonzalo
 */
@Service
@RequiredArgsConstructor
public class FuelTankQueryServiceImpl
        implements FuelTankQueryService {

    private final FuelTankRepository fuelTankRepository;

    @Override
    @Transactional(readOnly = true)
    public List<FuelTank> handle(
            GetAllFuelTanksQuery query
    ) {
        return fuelTankRepository.findAll();
    }
}