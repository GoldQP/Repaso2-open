package com.fueltrack.supply.platform.u202315007.supply.infrastructure.persistence.jpa.assemblers;

import com.fueltrack.supply.platform.u202315007.shared.domain.model.valueobjects.FuelVolume;
import com.fueltrack.supply.platform.u202315007.supply.domain.model.aggregates.FuelTank;
import com.fueltrack.supply.platform.u202315007.supply.infrastructure.persistence.jpa.entities.FuelTankPersistenceEntity;

/**
 * Converts between FuelTank domain and persistence representations.
 *
 * @author Gonzalo
 */
public final class FuelTankPersistenceAssembler {

    private FuelTankPersistenceAssembler() {
    }

    public static FuelTankPersistenceEntity toEntityFromDomain(
            FuelTank fuelTank
    ) {
        FuelTankPersistenceEntity entity =
                new FuelTankPersistenceEntity();

        updateEntityFromDomain(fuelTank, entity);

        return entity;
    }

    public static void updateEntityFromDomain(
            FuelTank fuelTank,
            FuelTankPersistenceEntity entity
    ) {
        FuelVolume availableVolume =
                fuelTank.getAvailableVolume();

        entity.setTankCode(fuelTank.getTankCode());
        entity.setLocationCode(fuelTank.getLocationCode());
        entity.setAvailableVolumeAmount(
                availableVolume.amount()
        );
        entity.setAvailableVolumeUnit(
                availableVolume.unit()
        );
        entity.setActiveAllocationId(
                fuelTank.getActiveAllocationId()
        );
    }

    public static FuelTank toDomainFromEntity(
            FuelTankPersistenceEntity entity
    ) {
        FuelVolume availableVolume = new FuelVolume(
                entity.getAvailableVolumeAmount(),
                entity.getAvailableVolumeUnit()
        );

        return FuelTank.reconstitute(
                entity.getId(),
                entity.getTankCode(),
                entity.getLocationCode(),
                availableVolume,
                entity.getActiveAllocationId()
        );
    }
}
