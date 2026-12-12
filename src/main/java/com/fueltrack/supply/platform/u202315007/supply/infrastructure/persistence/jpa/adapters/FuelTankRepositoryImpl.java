package com.fueltrack.supply.platform.u202315007.supply.infrastructure.persistence.jpa.adapters;

import com.fueltrack.supply.platform.u202315007.supply.domain.exceptions.ConcurrentFuelAllocationException;
import com.fueltrack.supply.platform.u202315007.supply.domain.exceptions.FuelTankNotFoundException;
import com.fueltrack.supply.platform.u202315007.supply.domain.model.aggregates.FuelTank;
import com.fueltrack.supply.platform.u202315007.supply.domain.repositories.FuelTankRepository;
import com.fueltrack.supply.platform.u202315007.supply.infrastructure.persistence.jpa.assemblers.FuelTankPersistenceAssembler;
import com.fueltrack.supply.platform.u202315007.supply.infrastructure.persistence.jpa.entities.FuelTankPersistenceEntity;
import com.fueltrack.supply.platform.u202315007.supply.infrastructure.persistence.jpa.repositories.FuelTankPersistenceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * JPA adapter for the FuelTank domain repository.
 *
 * @author Gonzalo
 */
@Repository
@RequiredArgsConstructor
public class FuelTankRepositoryImpl
        implements FuelTankRepository {

    private final FuelTankPersistenceRepository
            persistenceRepository;

    @Override
    public Optional<FuelTank> findById(Long id) {
        return persistenceRepository
                .findById(id)
                .map(
                        FuelTankPersistenceAssembler
                                ::toDomainFromEntity
                );
    }

    @Override
    public List<FuelTank> findAll() {
        return persistenceRepository
                .findAll()
                .stream()
                .map(
                        FuelTankPersistenceAssembler
                                ::toDomainFromEntity
                )
                .toList();
    }

    @Override
    public FuelTank save(FuelTank fuelTank) {
        try {
            FuelTankPersistenceEntity entity;

            if (fuelTank.getId() == null) {
                entity = FuelTankPersistenceAssembler
                        .toEntityFromDomain(fuelTank);
            } else {
                entity = persistenceRepository
                        .findById(fuelTank.getId())
                        .orElseThrow(
                                () -> new FuelTankNotFoundException(
                                        fuelTank.getId()
                                )
                        );

                FuelTankPersistenceAssembler
                        .updateEntityFromDomain(
                                fuelTank,
                                entity
                        );
            }

            FuelTankPersistenceEntity savedEntity =
                    persistenceRepository.saveAndFlush(entity);

            return FuelTankPersistenceAssembler
                    .toDomainFromEntity(savedEntity);

        } catch (
                OptimisticLockingFailureException exception
        ) {
            throw new ConcurrentFuelAllocationException(
                    fuelTank.getId(),
                    exception
            );
        }
    }

    @Override
    public long count() {
        return persistenceRepository.count();
    }
}