package com.fueltrack.supply.platform.u202315007.supply.infrastructure.persistence.jpa.assemblers;

import com.fueltrack.supply.platform.u202315007.shared.domain.model.valueobjects.FuelVolume;
import com.fueltrack.supply.platform.u202315007.supply.domain.model.aggregates.FuelAllocation;
import com.fueltrack.supply.platform.u202315007.supply.infrastructure.persistence.jpa.entities.FuelAllocationPersistenceEntity;

/**
 * Converts between FuelAllocation domain and persistence representations.
 *
 * @author Gonzalo
 */
public final class FuelAllocationPersistenceAssembler {

    private FuelAllocationPersistenceAssembler() {
    }

    public static FuelAllocationPersistenceEntity toEntityFromDomain(
            FuelAllocation fuelAllocation
    ) {
        FuelAllocationPersistenceEntity entity =
                new FuelAllocationPersistenceEntity();

        FuelVolume requestedVolume =
                fuelAllocation.getRequestedVolume();

        entity.setTankId(fuelAllocation.getTankId());
        entity.setCustomerCode(
                fuelAllocation.getCustomerCode()
        );
        entity.setRequestedVolumeAmount(
                requestedVolume.amount()
        );
        entity.setRequestedVolumeUnit(
                requestedVolume.unit()
        );
        entity.setAllocationStatus(
                fuelAllocation.getAllocationStatus()
        );
        entity.setRequestedAt(
                fuelAllocation.getRequestedAt()
        );

        return entity;
    }

    public static FuelAllocation toDomainFromEntity(
            FuelAllocationPersistenceEntity entity
    ) {
        FuelVolume requestedVolume = new FuelVolume(
                entity.getRequestedVolumeAmount(),
                entity.getRequestedVolumeUnit()
        );

        return FuelAllocation.reconstitute(
                entity.getId(),
                entity.getTankId(),
                entity.getCustomerCode(),
                requestedVolume,
                entity.getAllocationStatus(),
                entity.getRequestedAt()
        );
    }
}
