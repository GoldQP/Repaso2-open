package com.fueltrack.supply.platform.u202315007.supply.infrastructure.persistence.jpa.repositories;

import com.fueltrack.supply.platform.u202315007.supply.infrastructure.persistence.jpa.entities.FuelTankPersistenceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Spring Data repository for fuel tank persistence entities.
 *
 * @author Gonzalo
 */
@Repository
public interface FuelTankPersistenceRepository
        extends JpaRepository<FuelTankPersistenceEntity, Long> {
}