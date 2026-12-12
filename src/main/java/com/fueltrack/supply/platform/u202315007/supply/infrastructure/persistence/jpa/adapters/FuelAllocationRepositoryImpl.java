package com.fueltrack.supply.platform.u202315007.supply.infrastructure.persistence.jpa.adapters;

import com.fueltrack.supply.platform.u202315007.supply.domain.model.aggregates.FuelAllocation;
import com.fueltrack.supply.platform.u202315007.supply.domain.repositories.FuelAllocationRepository;
import com.fueltrack.supply.platform.u202315007.supply.infrastructure.persistence.jpa.assemblers.FuelAllocationPersistenceAssembler;
import com.fueltrack.supply.platform.u202315007.supply.infrastructure.persistence.jpa.entities.FuelAllocationPersistenceEntity;
import com.fueltrack.supply.platform.u202315007.supply.infrastructure.persistence.jpa.repositories.FuelAllocationPersistenceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * JPA adapter for the FuelAllocation domain repository.
 *
 * @author Gonzalo
 */
@Repository
@RequiredArgsConstructor
public class FuelAllocationRepositoryImpl
        implements FuelAllocationRepository {

    private final FuelAllocationPersistenceRepository
            persistenceRepository;

    @Override
    public FuelAllocation save(
            FuelAllocation fuelAllocation
    ) {
        FuelAllocationPersistenceEntity entity =
                FuelAllocationPersistenceAssembler
                        .toEntityFromDomain(fuelAllocation);

        FuelAllocationPersistenceEntity savedEntity =
                persistenceRepository.saveAndFlush(entity);

        return FuelAllocationPersistenceAssembler
                .toDomainFromEntity(savedEntity);
    }
}