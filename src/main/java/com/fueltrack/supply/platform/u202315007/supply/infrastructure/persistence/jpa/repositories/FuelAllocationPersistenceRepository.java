package com.fueltrack.supply.platform.u202315007.supply.infrastructure.persistence.jpa.repositories;

import com.fueltrack.supply.platform.u202315007.supply.infrastructure.persistence.jpa.entities.FuelAllocationPersistenceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Spring Data repository for fuel allocation persistence entities.
 *
 * @author Gonzalo
 */
@Repository
public interface FuelAllocationPersistenceRepository
        extends JpaRepository<FuelAllocationPersistenceEntity, Long> {
}